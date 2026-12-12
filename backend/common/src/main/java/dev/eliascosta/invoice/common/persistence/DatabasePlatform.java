package dev.eliascosta.invoice.common.persistence;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import javax.sql.DataSource;
import org.jspecify.annotations.Nullable;

/**
 * Database behind the technical tables ({@code idempotency_keys}, {@code processed_events}, {@code
 * outbox_events}). The statements that must be atomic under concurrency have no portable form, so
 * each one has a version per database (D-074), chosen from the service's own connection.
 *
 * <p>On MySQL those statements read the affected-row count: a duplicate event or a live idempotency
 * key reports 0 only when the Connector/J URL carries {@value #MYSQL_AFFECTED_ROWS} (D-073).
 * Without it the driver counts matched rows, the duplicate reports 1 and its effect runs again, so
 * the detection refuses such a connection (D-078).
 */
public enum DatabasePlatform {
  POSTGRESQL,
  MYSQL;

  /** Connector/J parameter the MySQL statements depend on. */
  public static final String MYSQL_AFFECTED_ROWS = "useAffectedRows=true";

  /**
   * Reads the product name and URL of one connection from the pool.
   *
   * @throws IllegalStateException for a database other than PostgreSQL or MySQL, or a MySQL URL
   *     without {@value #MYSQL_AFFECTED_ROWS}
   */
  public static DatabasePlatform detect(DataSource dataSource) {
    try (Connection connection = dataSource.getConnection()) {
      DatabaseMetaData metaData = connection.getMetaData();
      return of(metaData.getDatabaseProductName(), metaData.getURL());
    } catch (SQLException e) {
      throw new IllegalStateException("Could not read the database metadata", e);
    }
  }

  /** Picks this platform's version of a statement (or of anything else that varies by database). */
  public <T> T select(T postgresql, T mysql) {
    return switch (this) {
      case POSTGRESQL -> postgresql;
      case MYSQL -> mysql;
    };
  }

  static DatabasePlatform of(String productName, @Nullable String url) {
    if ("PostgreSQL".equalsIgnoreCase(productName)) {
      return POSTGRESQL;
    }
    if ("MySQL".equalsIgnoreCase(productName)) {
      if (!reportsAffectedRows(url)) {
        throw new IllegalStateException(
            "The MySQL JDBC URL must set "
                + MYSQL_AFFECTED_ROWS
                + " (D-073): without it a duplicate event or a live idempotency key is reported as"
                + " a changed row and processed again. URL: "
                + url);
      }
      return MYSQL;
    }
    throw new IllegalStateException(
        "Unsupported database for the technical tables: "
            + productName
            + " (expected PostgreSQL or MySQL)");
  }

  private static boolean reportsAffectedRows(@Nullable String url) {
    if (url == null || url.indexOf('?') < 0) {
      return false;
    }
    String query = url.substring(url.indexOf('?') + 1);
    return Arrays.stream(query.split("&"))
        .map(parameter -> parameter.trim().toLowerCase(Locale.ROOT))
        .anyMatch(MYSQL_AFFECTED_ROWS.toLowerCase(Locale.ROOT)::equals);
  }
}
