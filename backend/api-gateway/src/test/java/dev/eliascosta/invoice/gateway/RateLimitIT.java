package dev.eliascosta.invoice.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Rate limit of the Gateway against a real Redis (RNF-SEC-09, RNF-RES-07), on the image version of
 * the Compose stack (D-096).
 *
 * <p>The bucket is refilled on whole seconds, so the exact number of accepted requests depends on
 * when the test runs. A full bucket always accepts {@value #BURST} requests in a row, and at one
 * token per second the next {@value #BURST} cannot all pass: the tests assert only that.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {RateLimitIT.REPLENISH_RATE_SETTING, RateLimitIT.BURST_SETTING})
@Testcontainers
class RateLimitIT {

  static final int BURST = 10;
  static final String REPLENISH_RATE_SETTING = "invoice.rate-limit.replenish-rate=1";
  static final String BURST_SETTING = "invoice.rate-limit.burst-capacity=" + BURST;

  private static final String PRODUCTS = "/api/stock/products";
  private static final String INVOICES = "/api/billing/invoices";
  private static final String FORWARDED_FOR = "X-Forwarded-For";
  private static final String TRACE_ID = "X-Trace-Id";
  private static final String REMAINING = "X-RateLimit-Remaining";
  private static final int REDIS_PORT = 6379;

  @Container @ServiceConnection static final GenericContainer<?> redis = redisContainer();

  private static final HttpServer SERVICES = startServices();
  private static int lastClient;

  @LocalServerPort private int port;
  private WebTestClient gateway;

  @DynamicPropertySource
  static void serviceUrls(DynamicPropertyRegistry registry) {
    registry.add("invoice.stock.base-url", RateLimitIT::servicesUrl);
    registry.add("invoice.billing.base-url", RateLimitIT::servicesUrl);
  }

  @BeforeEach
  void bindClient() {
    gateway = clientOf(port);
  }

  @AfterAll
  static void stopServices() {
    SERVICES.stop(0);
  }

  @Test
  void answersTooManyRequestsWithTheProblemOfTheCatalogueAboveTheLimit() {
    String client = newClient();

    for (int request = 1; request <= BURST; request++) {
      var accepted = get(gateway, PRODUCTS, client);
      assertThat(accepted.getStatus()).isEqualTo(HttpStatus.OK);
      assertThat(accepted.getResponseHeaders().getFirst("X-RateLimit-Burst-Capacity"))
          .isEqualTo(String.valueOf(BURST));
      assertThat(accepted.getResponseHeaders().getFirst("X-RateLimit-Replenish-Rate"))
          .isEqualTo("1");
    }
    var rejected = firstRejection(() -> get(gateway, PRODUCTS + "?page=2", client));

    HttpHeaders headers = rejected.getResponseHeaders();
    assertThat(headers.getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
    assertThat(headers.getFirst(HttpHeaders.RETRY_AFTER)).isEqualTo("1");
    assertThat(headers.getFirst(REMAINING)).isEqualTo("0");
    assertThat(headers.get(TRACE_ID)).hasSize(1);

    var problem = JsonPath.parse(rejected.getResponseBody());
    assertThat(problem.<String>read("$.type")).isEqualTo("urn:problem-type:rate-limit-exceeded");
    assertThat(problem.<String>read("$.title")).isEqualTo("Limite de requisições excedido");
    assertThat(problem.<Integer>read("$.status")).isEqualTo(429);
    assertThat(problem.<String>read("$.detail"))
        .isEqualTo("Muitas requisições em pouco tempo. Aguarde um instante e tente novamente.");
    assertThat(problem.<String>read("$.instance")).isEqualTo(PRODUCTS);
    assertThat(problem.<String>read("$.traceId")).isEqualTo(headers.getFirst(TRACE_ID));
    assertThat(Instant.parse(problem.read("$.timestamp")))
        .isBetween(Instant.now().minusSeconds(60), Instant.now());
  }

  @Test
  void countsEachClientSeparately() {
    String client = newClient();
    exhaust(gateway, PRODUCTS, client);

    assertFullBucket(get(gateway, PRODUCTS, newClient()));
  }

  @Test
  void ignoresForgedAddressesAtTheStartOfForwardedFor() {
    String client = newClient();

    // A new forged address per request: trusting the first entry would never reach the limit.
    firstRejection(() -> get(gateway, PRODUCTS, newClient() + ", " + client));

    // The requests above were counted for the address at the end.
    firstRejection(() -> get(gateway, PRODUCTS, client), BURST);
  }

  @Test
  void countsStockAndBillingSeparately() {
    String client = newClient();
    exhaust(gateway, PRODUCTS, client);

    assertFullBucket(get(gateway, INVOICES, client));
  }

  @Test
  void sharesTheCountBetweenGatewayInstances() {
    String client = newClient();
    try (var other = startGateway(redis)) {
      exhaust(gateway, PRODUCTS, client);

      // With a counter in memory, the other instance would accept a whole burst first.
      firstRejection(() -> get(clientOf(portOf(other)), PRODUCTS, client), BURST);
    }
  }

  @Test
  void keepsServingFastAndHealthyWhenRedisStops() {
    try (var ownRedis = redisContainer()) {
      ownRedis.start();
      try (var context = startGateway(ownRedis)) {
        WebTestClient client = clientOf(portOf(context));
        String address = newClient();
        assertFullBucket(get(client, PRODUCTS, address));

        ownRedis.stop();

        for (int request = 1; request <= 2 * BURST; request++) {
          long start = System.nanoTime();
          var response = get(client, PRODUCTS, address);
          Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

          assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);
          assertThat(response.getResponseHeaders().getFirst(REMAINING)).isEqualTo("-1");
          assertThat(elapsed).isLessThan(Duration.ofSeconds(1));
        }
        client
            .get()
            .uri("/actuator/health")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody()
            .jsonPath("$.status")
            .isEqualTo("UP");
      }
    }
  }

  /**
   * The first connection is opened synchronously, one request at a time. Without the overall limit
   * of D-102, requests queue behind it and block the threads that serve HTTP.
   */
  @Test
  void keepsServingConcurrentRequestsFastWhenRedisNeverAnswersTheFirstConnection()
      throws IOException {
    int concurrent = 4 * BURST;
    // The backlog completes the TCP handshakes, and nothing ever reads the connections.
    try (var silentRedis = new ServerSocket(0, 10 * concurrent, InetAddress.getLoopbackAddress());
        var context = startGateway("127.0.0.1", silentRedis.getLocalPort());
        var http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
      var request =
          HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + portOf(context) + PRODUCTS))
              .build();

      var responses =
          Stream.generate(() -> http.sendAsync(request, HttpResponse.BodyHandlers.discarding()))
              .limit(concurrent)
              .toList();

      assertThat(CompletableFuture.allOf(responses.toArray(CompletableFuture[]::new)))
          .succeedsWithin(Duration.ofSeconds(3));
      assertThat(responses)
          .extracting(CompletableFuture::join)
          .allSatisfy(
              response -> {
                assertThat(response.statusCode()).isEqualTo(200);
                assertThat(response.headers().firstValue(REMAINING)).contains("-1");
              });
    }
  }

  private static void exhaust(WebTestClient gateway, String path, String client) {
    firstRejection(() -> get(gateway, path, client));
  }

  private static EntityExchangeResult<String> firstRejection(
      Supplier<EntityExchangeResult<String>> request) {
    return firstRejection(request, 2 * BURST);
  }

  /** Repeats the request until the first 429, which must come within the given attempts. */
  private static EntityExchangeResult<String> firstRejection(
      Supplier<EntityExchangeResult<String>> request, int attempts) {
    for (int attempt = 1; attempt <= attempts; attempt++) {
      var result = request.get();
      HttpStatusCode status = result.getStatus();
      if (status.isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS)) {
        return result;
      }
      assertThat(status).isEqualTo(HttpStatus.OK);
    }
    throw new AssertionError("No 429 in " + attempts + " requests");
  }

  private static void assertFullBucket(EntityExchangeResult<String> firstResponse) {
    assertThat(firstResponse.getStatus()).isEqualTo(HttpStatus.OK);
    assertThat(firstResponse.getResponseHeaders().getFirst(REMAINING))
        .isEqualTo(String.valueOf(BURST - 1));
  }

  private static EntityExchangeResult<String> get(
      WebTestClient gateway, String path, String forwardedFor) {
    return gateway
        .get()
        .uri(path)
        .header(FORWARDED_FOR, forwardedFor)
        .exchange()
        .expectBody(String.class)
        .returnResult();
  }

  /** An address no other test has used, so every test starts with a full bucket. */
  private static synchronized String newClient() {
    lastClient++;
    return "10.0." + lastClient / 256 + "." + lastClient % 256;
  }

  private static GenericContainer<?> redisContainer() {
    return new GenericContainer<>("redis:8.12.2-alpine").withExposedPorts(REDIS_PORT);
  }

  private static ConfigurableApplicationContext startGateway(GenericContainer<?> redis) {
    return startGateway(redis.getHost(), redis.getMappedPort(REDIS_PORT));
  }

  private static ConfigurableApplicationContext startGateway(String redisHost, int redisPort) {
    return new SpringApplicationBuilder(GatewayApplication.class)
        .run(
            "--server.port=0",
            "--spring.data.redis.host=" + redisHost,
            "--spring.data.redis.port=" + redisPort,
            "--invoice.stock.base-url=" + servicesUrl(),
            "--invoice.billing.base-url=" + servicesUrl(),
            "--" + REPLENISH_RATE_SETTING,
            "--" + BURST_SETTING);
  }

  private static int portOf(ConfigurableApplicationContext context) {
    return context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
  }

  private static WebTestClient clientOf(int port) {
    return WebTestClient.bindToServer().baseUrl("http://127.0.0.1:" + port).build();
  }

  /** Stands for both services: any route answers 200 without a body. */
  private static HttpServer startServices() {
    try {
      HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      server.createContext(
          "/",
          exchange -> {
            try (exchange) {
              exchange.sendResponseHeaders(200, -1);
            }
          });
      server.start();
      return server;
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }

  private static String servicesUrl() {
    return "http://127.0.0.1:" + SERVICES.getAddress().getPort();
  }
}
