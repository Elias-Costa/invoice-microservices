package dev.eliascosta.invoice.common.error.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.eliascosta.invoice.common.testsupport.TestDatabase;
import dev.eliascosta.invoice.sampleintegrity.SampleIntegrityApplication;
import dev.eliascosta.invoice.sampleintegrity.SampleItemController.Flush;
import dev.eliascosta.invoice.sampleintegrity.SampleItemController.SampleItemRequest;
import dev.eliascosta.invoice.sampleintegrity.SampleItemEntity;
import dev.eliascosta.invoice.sampleintegrity.SampleItemRepository;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.json.JsonMapper;

/**
 * The safety net of D-011 against a real PostgreSQL or MySQL ({@link TestDatabase}, D-077): a
 * violation that the application did not pre-check, written through JPA as the services write,
 * answers 409 {@code unique-constraint-violation} for a duplicate key and 422 {@code
 * data-integrity-violation} for any other constraint, on both databases (D-084, D-085).
 *
 * <p>The table is {@code sample_items}, created by {@code db/sample_items.sql} for this test only
 * (D-086). Each case writes in both ways of {@link Flush}, since the violation reaches the handler
 * through a different Spring translation in each.
 */
@SpringBootTest(
    classes = SampleIntegrityApplication.class,
    properties = {
      "spring.jpa.hibernate.ddl-auto=validate",
      "spring.jpa.open-in-view=false",
      "spring.jpa.properties.hibernate.jdbc.time_zone=UTC",
      // PostgreSQL's default; MySQL's is REPEATABLE READ (D-073)
      "spring.datasource.hikari.transaction-isolation=TRANSACTION_READ_COMMITTED",
      // Runs before Hibernate validates the mapping of sample_items
      "spring.sql.init.mode=always",
      "spring.sql.init.schema-locations=classpath:db/sample_items.sql"
    })
@AutoConfigureMockMvc
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class DataIntegrityViolationIT {

  @Container @ServiceConnection
  static final JdbcDatabaseContainer<?> database = TestDatabase.container();

  private static final boolean MYSQL =
      "mysql".equals(System.getProperty(TestDatabase.PROPERTY, "postgresql"));
  private static final String URN = "urn:problem-type:";
  private static final String CODE = "PARAFUSO-M6";
  private static final JsonMapper JSON = JsonMapper.builder().build();

  @Autowired private MockMvc mockMvc;
  @Autowired private SampleItemRepository repository;

  @BeforeEach
  void cleanSlate() {
    repository.deleteAllInBatch();
  }

  private ResultActions create(Flush flush, long id, @Nullable String code, int quantity)
      throws Exception {
    return mockMvc.perform(
        post("/items")
            .param("flush", flush.name())
            .contentType(MediaType.APPLICATION_JSON)
            .content(JSON.writeValueAsString(new SampleItemRequest(id, code, quantity))));
  }

  private static ResultMatcher[] problem(int status, String slug) {
    return new ResultMatcher[] {
      status().is(status),
      content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON),
      jsonPath("$.status").value(status),
      jsonPath("$.type").value(URN + slug),
      jsonPath("$.instance").value("/items"),
    };
  }

  @ParameterizedTest(name = "flush on {0}")
  @EnumSource(Flush.class)
  void repeatedCodeIs409UniqueConstraintViolation(Flush flush, CapturedOutput output)
      throws Exception {
    create(flush, 1, CODE, 10).andExpect(status().isCreated());

    create(flush, 2, CODE, 5)
        .andExpectAll(problem(409, "unique-constraint-violation"))
        .andExpect(jsonPath("$.title").value("Registro duplicado"));

    assertThat(repository.findAll()).extracting(SampleItemEntity::getId).containsExactly(1L);
    // The database reports it in its own terms, and Spring does not turn it into a
    // DuplicateKeyException: the handler recognizes the duplicate key by the root cause (D-085)
    assertThat(output)
        .contains(MYSQL ? "sqlState=23000, errorCode=1062" : "sqlState=23505")
        .doesNotContain("DuplicateKeyException");
  }

  // On MySQL a NOT NULL violation shares SQLState 23000 with the duplicate entry (D-085)
  @ParameterizedTest(name = "flush on {0}")
  @EnumSource(Flush.class)
  void missingCodeIs422DataIntegrityViolation(Flush flush, CapturedOutput output) throws Exception {
    create(flush, 1, null, 10)
        .andExpectAll(problem(422, "data-integrity-violation"))
        .andExpect(jsonPath("$.title").value("Violação de integridade"));

    assertThat(repository.count()).isZero();
    assertThat(output).contains(MYSQL ? "sqlState=23000, errorCode=1048" : "sqlState=23502");
  }

  @ParameterizedTest(name = "flush on {0}")
  @EnumSource(Flush.class)
  void negativeQuantityIs422DataIntegrityViolation(Flush flush, CapturedOutput output)
      throws Exception {
    create(flush, 1, CODE, -1)
        .andExpectAll(problem(422, "data-integrity-violation"))
        .andExpect(jsonPath("$.title").value("Violação de integridade"));

    assertThat(repository.count()).isZero();
    assertThat(output).contains(MYSQL ? "sqlState=HY000, errorCode=3819" : "sqlState=23514");
  }
}
