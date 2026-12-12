package dev.eliascosta.invoice.common.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.Map;

/**
 * Runs a native modifying statement the way Spring Data runs {@code @Modifying(flushAutomatically =
 * true, clearAutomatically = true)}: pending changes are flushed first, and the persistence context
 * is cleared afterwards so no managed entity keeps a state the statement changed. Used by the
 * repository fragments whose SQL varies by {@link DatabasePlatform}.
 */
public final class NativeModifyingQuery {

  private NativeModifyingQuery() {}

  /**
   * @return the row count reported by the driver
   */
  public static int execute(EntityManager entityManager, String sql, Map<String, ?> parameters) {
    entityManager.flush();
    Query query = entityManager.createNativeQuery(sql);
    parameters.forEach(query::setParameter);
    int rows = query.executeUpdate();
    entityManager.clear();
    return rows;
  }
}
