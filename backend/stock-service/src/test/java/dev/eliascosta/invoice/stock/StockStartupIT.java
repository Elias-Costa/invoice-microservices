package dev.eliascosta.invoice.stock;

import static org.assertj.core.api.Assertions.assertThat;

import dev.eliascosta.invoice.common.idempotency.IdempotencyKeyEntity;
import dev.eliascosta.invoice.common.messaging.ProcessedEventEntity;
import dev.eliascosta.invoice.common.outbox.OutboxEventEntity;
import dev.eliascosta.invoice.stock.testsupport.TestDatabase;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.metamodel.EntityType;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.hibernate.cfg.SchemaToolingSettings;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.JsonNode;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class StockStartupIT {

  @Container @ServiceConnection static final MySQLContainer mysql = TestDatabase.container();

  @Container @ServiceConnection
  static final KafkaContainer kafka = new KafkaContainer("apache/kafka-native:4.2.1");

  @Autowired private Flyway flyway;
  @Autowired private EntityManagerFactory entityManagerFactory;
  @Autowired private JdbcTemplate jdbc;
  @Autowired private KafkaAdmin kafkaAdmin;
  @LocalServerPort private int port;

  @Test
  void appliesFlywayMigrationsAndValidatesTheSharedJpaMappings() {
    // Outside the demo profile Flyway does not read the seed folder (D-075, D-080).
    assertThat(flyway.info().applied())
        .extracting(MigrationInfo::getScript)
        .containsExactly(
            "V1__create_products.sql",
            "V2__create_stock_movements.sql",
            "V3__create_invoice_debits.sql",
            "V4__create_technical_tables.sql");
    assertThat(flyway.info().pending()).isEmpty();
    assertThat(entityManagerFactory.getProperties())
        .containsEntry(SchemaToolingSettings.HBM2DDL_AUTO, "validate");
    assertThat(entityManagerFactory.getMetamodel().getEntities())
        .<Class<?>>extracting(EntityType::getJavaType)
        .contains(OutboxEventEntity.class, ProcessedEventEntity.class, IdempotencyKeyEntity.class);
  }

  @Test
  void runsOnMySqlWithTheSettingsTheConcurrencyAndUniquenessRulesDependOn() {
    assertThat(jdbc.queryForObject("SELECT VERSION()", String.class)).startsWith("8.4.");
    // The pool sets READ COMMITTED on every connection, instead of MySQL's REPEATABLE READ (D-073).
    assertThat(jdbc.queryForObject("SELECT @@transaction_isolation", String.class))
        .isEqualTo("READ-COMMITTED");
    // Every table compares case and accents like PostgreSQL does (D-073).
    assertThat(
            jdbc.queryForList(
                """
                SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME <> 'flyway_schema_history'
                """))
        .hasSize(6)
        .allSatisfy(
            table -> assertThat(table).containsEntry("TABLE_COLLATION", "utf8mb4_0900_as_cs"));
  }

  @Test
  void leavesDemoTablesEmptyOutsideTheDemoProfile() {
    assertThat(jdbc.queryForObject("SELECT count(*) FROM products", Long.class)).isZero();
    assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_movements", Long.class)).isZero();
    assertThat(jdbc.queryForObject("SELECT count(*) FROM invoice_debits", Long.class)).isZero();
  }

  @Test
  void exposesHealthAndInfoWithoutCredentials() {
    RestClient client = RestClient.create("http://127.0.0.1:" + port);
    var health = client.get().uri("/actuator/health").retrieve().toEntity(JsonNode.class);
    assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(health.getBody()).isNotNull();
    assertThat(health.getBody().path("status").asString()).isEqualTo("UP");
    assertThat(client.get().uri("/actuator/info").retrieve().toBodilessEntity().getStatusCode())
        .isEqualTo(HttpStatus.OK);
  }

  @Test
  void createsDebitTopicsAndTheirDeadLetterTopics() {
    var topics =
        kafkaAdmin.describeTopics(
            "stock.debit-requested",
            "stock.debit-confirmed",
            "stock.debit-rejected",
            "stock.debit-requested.DLT",
            "stock.debit-confirmed.DLT",
            "stock.debit-rejected.DLT");
    assertThat(topics)
        .hasSize(6)
        .allSatisfy(
            (name, topic) -> {
              assertThat(topic.partitions()).hasSize(name.endsWith(".DLT") ? 1 : 3);
            });
  }
}
