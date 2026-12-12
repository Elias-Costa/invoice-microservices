package dev.eliascosta.invoice.common.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

/** Detection of the database behind the technical tables (D-074) and its MySQL guard (D-078). */
class DatabasePlatformTest {

  @Test
  void postgresqlIsDetectedByProductName() {
    assertThat(DatabasePlatform.of("PostgreSQL", "jdbc:postgresql://localhost:5433/stock_db"))
        .isEqualTo(DatabasePlatform.POSTGRESQL);
  }

  @Test
  void mysqlIsDetectedWhenTheUrlReportsAffectedRows() {
    assertThat(
            DatabasePlatform.of(
                "MySQL",
                "jdbc:mysql://localhost:3307/stock_db?connectionTimeZone=UTC&useAffectedRows=true"))
        .isEqualTo(DatabasePlatform.MYSQL);
  }

  @Test
  void mysqlParameterIsMatchedIgnoringCase() {
    assertThat(DatabasePlatform.of("MySQL", "jdbc:mysql://db:3306/stock_db?UseAffectedRows=TRUE"))
        .isEqualTo(DatabasePlatform.MYSQL);
  }

  @Test
  void mysqlWithoutAffectedRowsIsRefused() {
    assertThatIllegalStateException()
        .isThrownBy(
            () ->
                DatabasePlatform.of(
                    "MySQL", "jdbc:mysql://localhost:3307/stock_db?connectionTimeZone=UTC"))
        .withMessageContaining("useAffectedRows=true")
        .withMessageContaining("D-073");
  }

  @Test
  void mysqlWithAffectedRowsDisabledIsRefused() {
    assertThatIllegalStateException()
        .isThrownBy(
            () ->
                DatabasePlatform.of(
                    "MySQL", "jdbc:mysql://localhost:3307/stock_db?useAffectedRows=false"));
  }

  @Test
  void mysqlWithoutAnyUrlIsRefused() {
    assertThatIllegalStateException().isThrownBy(() -> DatabasePlatform.of("MySQL", null));
  }

  @Test
  void otherDatabasesAreRefused() {
    assertThatIllegalStateException()
        .isThrownBy(() -> DatabasePlatform.of("H2", "jdbc:h2:mem:test"))
        .withMessageContaining("Unsupported database")
        .withMessageContaining("H2");
  }

  @Test
  void selectReturnsThePlatformsVersion() {
    assertThat(DatabasePlatform.POSTGRESQL.select("pg", "my")).isEqualTo("pg");
    assertThat(DatabasePlatform.MYSQL.select("pg", "my")).isEqualTo("my");
  }

  @Test
  void detectReadsOneConnectionAndClosesIt() throws SQLException {
    DataSource dataSource = mock(DataSource.class);
    Connection connection = mock(Connection.class);
    DatabaseMetaData metaData = mock(DatabaseMetaData.class);
    when(dataSource.getConnection()).thenReturn(connection);
    when(connection.getMetaData()).thenReturn(metaData);
    when(metaData.getDatabaseProductName()).thenReturn("MySQL");
    when(metaData.getURL()).thenReturn("jdbc:mysql://localhost:3307/stock_db?useAffectedRows=true");

    assertThat(DatabasePlatform.detect(dataSource)).isEqualTo(DatabasePlatform.MYSQL);
    verify(connection).close();
  }

  @Test
  void detectReportsAConnectionFailure() throws SQLException {
    DataSource dataSource = mock(DataSource.class);
    when(dataSource.getConnection()).thenThrow(new SQLException("connection refused"));

    assertThatIllegalStateException()
        .isThrownBy(() -> DatabasePlatform.detect(dataSource))
        .withMessageContaining("database metadata")
        .withCauseInstanceOf(SQLException.class);
  }
}
