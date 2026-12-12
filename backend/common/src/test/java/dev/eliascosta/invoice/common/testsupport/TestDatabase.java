package dev.eliascosta.invoice.common.testsupport;

import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Database of the {@code common} integration tests (D-077). The two Failsafe executions of {@code
 * common/pom.xml} run the suite once per database, choosing it through the system property {@value
 * #PROPERTY}: {@code postgresql} (the default, also in the IDE) or {@code mysql}. Each container
 * starts with the reference DDL of the technical tables for its database.
 */
public final class TestDatabase {

  /** System property that chooses the database. */
  public static final String PROPERTY = "invoice.test.database";

  private TestDatabase() {}

  /**
   * The container for the chosen database. On MySQL the URL carries the Connector/J parameters of
   * D-073, which the detection of the platform requires (D-078).
   */
  public static JdbcDatabaseContainer<?> container() {
    String database = System.getProperty(PROPERTY, "postgresql");
    return switch (database) {
      case "postgresql" ->
          new PostgreSQLContainer("postgres:16-alpine").withInitScript("db/technical_tables.sql");
      case "mysql" ->
          new MySQLContainer("mysql:8.4")
              .withInitScript("db/technical_tables_mysql.sql")
              .withUrlParam("useAffectedRows", "true")
              .withUrlParam("connectionTimeZone", "UTC");
      default ->
          throw new IllegalArgumentException(
              PROPERTY + " must be postgresql or mysql, was: " + database);
    };
  }
}
