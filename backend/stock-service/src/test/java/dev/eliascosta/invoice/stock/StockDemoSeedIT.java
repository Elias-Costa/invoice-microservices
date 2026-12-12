package dev.eliascosta.invoice.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.eliascosta.invoice.stock.domain.model.InvoiceDebit.Confirmed;
import dev.eliascosta.invoice.stock.domain.model.InvoiceDebit.ConfirmedItem;
import dev.eliascosta.invoice.stock.domain.model.Money;
import dev.eliascosta.invoice.stock.domain.model.MovementType;
import dev.eliascosta.invoice.stock.domain.model.StockMovement;
import dev.eliascosta.invoice.stock.domain.port.out.InvoiceDebitRepository;
import dev.eliascosta.invoice.stock.domain.port.out.ProductRepository;
import dev.eliascosta.invoice.stock.domain.port.out.StockMovementRepository;
import dev.eliascosta.invoice.stock.testsupport.TestDatabase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mysql.MySQLContainer;

/** Demo seed on MySQL (modelo-de-dados.md §13.1–§13.3; D-075, D-080, D-081). */
@SpringBootTest
@ActiveProfiles({"test", "demo"})
@Testcontainers
class StockDemoSeedIT {

  private static final String SEED = "db/seed/R__seed_demo.sql";
  private static final UUID SCREW = UUID.fromString("a0000000-0000-4000-8000-000000000001");
  private static final UUID NUT = UUID.fromString("a0000000-0000-4000-8000-000000000002");
  private static final UUID TAPE_MEASURE = UUID.fromString("a0000000-0000-4000-8000-000000000007");
  private static final UUID DRILL_BIT = UUID.fromString("a0000000-0000-4000-8000-000000000009");
  private static final UUID HAND_SAW = UUID.fromString("a0000000-0000-4000-8000-000000000012");
  private static final UUID FIRST_INVOICE = UUID.fromString("b0000000-0000-4000-8000-000000000001");
  private static final UUID FIRST_PRINT = UUID.fromString("d0000000-0000-4000-8000-000000000001");

  @Container @ServiceConnection static final MySQLContainer mysql = TestDatabase.container();

  @Container @ServiceConnection
  static final KafkaContainer kafka = new KafkaContainer("apache/kafka-native:4.2.1");

  @Autowired private Flyway flyway;
  @Autowired private DataSource dataSource;
  @Autowired private JdbcTemplate jdbc;
  @Autowired private ProductRepository products;
  @Autowired private StockMovementRepository movements;
  @Autowired private InvoiceDebitRepository debits;

  @Test
  void loadsTheDemoProductsWithTheIdsTheBillingSeedReferences() {
    assertThat(flyway.info().applied())
        .extracting(MigrationInfo::getScript)
        .containsExactly(
            "V1__create_products.sql",
            "V2__create_stock_movements.sql",
            "V3__create_invoice_debits.sql",
            "V4__create_technical_tables.sql",
            "R__seed_demo.sql");
    assertThat(jdbc.queryForObject("SELECT count(*) FROM products", Long.class)).isEqualTo(12);
    assertThat(jdbc.queryForObject("SELECT count(*) FROM products WHERE active", Long.class))
        .isEqualTo(11);
    // UUID_TO_BIN in the seed must produce the bytes Hibernate reads for the same UUID.
    assertThat(products.findById(TAPE_MEASURE))
        .hasValueSatisfying(
            product -> {
              assertThat(product.getCode().value()).isEqualTo("TRE-5M");
              assertThat(product.getUnitPrice()).isEqualTo(new Money(new BigDecimal("22.00")));
              assertThat(product.getBalance().value()).isOne();
              assertThat(product.isActive()).isTrue();
            });
    assertThat(products.findById(DRILL_BIT))
        .hasValueSatisfying(product -> assertThat(product.getBalance().value()).isZero());
    assertThat(products.findById(HAND_SAW))
        .hasValueSatisfying(
            product -> {
              assertThat(product.getDescription()).isEqualTo("Serrote manual 22\" (descontinuado)");
              assertThat(product.isActive()).isFalse();
            });
  }

  @Test
  void loadsTheInitialMovementsAndTheConfirmedDebitOfTheFirstInvoice() {
    assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_movements", Long.class))
        .isEqualTo(14);
    assertThat(
            jdbc.queryForObject(
                "SELECT count(*) FROM stock_movements WHERE type = 'INITIAL'", Long.class))
        .isEqualTo(12);
    List<StockMovement> screwHistory = movements.findByProductId(SCREW, 0, 10).content();
    assertThat(screwHistory)
        .extracting(
            StockMovement::getType,
            movement -> movement.getQuantity().value(),
            movement -> movement.getBalanceAfter().value(),
            StockMovement::getReferenceId,
            StockMovement::getReferenceNumber)
        .containsExactly(
            tuple(MovementType.INVOICE_DEBIT, 100, 500, FIRST_INVOICE, 1L),
            tuple(MovementType.INITIAL, 600, 600, null, null));

    assertThat(debits.findByPrintRequestId(FIRST_PRINT))
        .hasValueSatisfying(
            debit -> {
              assertThat(debit.getInvoiceId()).isEqualTo(FIRST_INVOICE);
              assertThat(debit.getInvoiceNumber()).isOne();
              assertThat(debit.getResult())
                  .isEqualTo(
                      new Confirmed(
                          List.of(
                              new ConfirmedItem(SCREW, 100, 500),
                              new ConfirmedItem(NUT, 100, 480))));
            });
    assertThat(debits.hasConfirmedDebit(FIRST_INVOICE)).isTrue();
  }

  @Test
  void leavesTheDataUnchangedWhenTheSeedRunsAgain() {
    Map<String, List<Map<String, Object>>> before = snapshot();

    new ResourceDatabasePopulator(new ClassPathResource(SEED)).execute(dataSource);

    assertThat(snapshot()).isEqualTo(before);
  }

  @Test
  void validatesTheSeededDatabaseWithoutTheDemoProfile() {
    // Same configuration as the application, minus the seed folder that only demo reads (D-080).
    Flyway withoutSeed =
        Flyway.configure()
            .configuration(flyway.getConfiguration())
            .locations("classpath:db/migration")
            .load();
    assertThatNoException().isThrownBy(withoutSeed::validate);
    assertThat(withoutSeed.migrate().migrationsExecuted).isZero();

    Flyway flywayDefaults =
        Flyway.configure()
            .configuration(withoutSeed.getConfiguration())
            .ignoreMigrationPatterns("*:future")
            .load();
    assertThatThrownBy(flywayDefaults::validate)
        .isInstanceOf(FlywayValidateException.class)
        .hasMessageContaining("seed demo");
  }

  private Map<String, List<Map<String, Object>>> snapshot() {
    return Map.of(
        "products",
        jdbc.queryForList(
            """
            SELECT BIN_TO_UUID(id) AS id, code, description, unit_price, balance, active, version,
                   created_at, updated_at
            FROM products ORDER BY code
            """),
        "stock_movements",
        jdbc.queryForList(
            """
            SELECT BIN_TO_UUID(id) AS id, type, quantity, balance_after, created_at
            FROM stock_movements ORDER BY id
            """),
        "invoice_debits",
        jdbc.queryForList(
            """
            SELECT BIN_TO_UUID(print_request_id) AS id, outcome, CAST(details AS CHAR) AS details,
                   processed_at
            FROM invoice_debits
            """));
  }
}
