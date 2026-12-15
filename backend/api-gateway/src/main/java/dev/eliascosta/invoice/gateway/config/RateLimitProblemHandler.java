package dev.eliascosta.invoice.gateway.config;

import java.net.URI;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ServerWebExchange;

/**
 * Turns the exception of the {@code RequestRateLimiter} filter ({@code throwOnLimit}) into the RFC
 * 9457 problem of {@code requisitos.md} §8.8 (D-095). The handler in {@code common} is built on the
 * Servlet stack and cannot be used here.
 *
 * <p>This is an advice rather than a {@code WebExceptionHandler} because the latter runs outside
 * the web filters and would not see the trace id that {@link TraceIdFilter} puts in the request.
 */
@RestControllerAdvice
class RateLimitProblemHandler {

  private static final URI TYPE = URI.create("urn:problem-type:rate-limit-exceeded");

  /** Seconds until the bucket has tokens again: it is refilled every second (D-092). */
  private static final String RETRY_AFTER_SECONDS = "1";

  @ExceptionHandler(HttpClientErrorException.TooManyRequests.class)
  ResponseEntity<ProblemDetail> handleRateLimitExceeded(ServerWebExchange exchange) {
    var request = exchange.getRequest();
    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.TOO_MANY_REQUESTS,
            "Muitas requisições em pouco tempo. Aguarde um instante e tente novamente.");
    problem.setType(TYPE);
    problem.setTitle("Limite de requisições excedido");
    problem.setInstance(URI.create(request.getPath().value()));
    problem.setProperty("traceId", request.getHeaders().getFirst(TraceIdFilter.TRACE_ID_HEADER));
    problem.setProperty("timestamp", Instant.now());
    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
        .header(HttpHeaders.RETRY_AFTER, RETRY_AFTER_SECONDS)
        .body(problem);
  }
}
