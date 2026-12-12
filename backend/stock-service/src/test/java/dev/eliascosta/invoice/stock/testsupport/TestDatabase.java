package dev.eliascosta.invoice.stock.testsupport;

import org.testcontainers.mysql.MySQLContainer;

/**
 * MySQL container of the stock-service integration tests (D-072). The JDBC URL carries the
 * Connector/J parameters of D-073, as the {@code local} and {@code docker} profiles do: without
 * {@code useAffectedRows=true} the common module refuses to start (D-078).
 */
public final class TestDatabase {

  private TestDatabase() {}

  /** A new {@code stock_db} container, to be shared by the tests of one class. */
  public static MySQLContainer container() {
    return new MySQLContainer("mysql:8.4")
        .withDatabaseName("stock_db")
        .withUrlParam("useAffectedRows", "true")
        .withUrlParam("connectionTimeZone", "UTC");
  }
}
