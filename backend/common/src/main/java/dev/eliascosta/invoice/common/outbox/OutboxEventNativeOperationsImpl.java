package dev.eliascosta.invoice.common.outbox;

import dev.eliascosta.invoice.common.persistence.DatabasePlatform;
import dev.eliascosta.invoice.common.persistence.NativeModifyingQuery;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * PostgreSQL and MySQL versions of {@link OutboxEventNativeOperations} (D-074), picked by the
 * {@link DatabasePlatform} of the service's connection. Not {@code final}: the transaction
 * attributes declared on the interface make Spring proxy this bean by subclassing it.
 */
class OutboxEventNativeOperationsImpl implements OutboxEventNativeOperations {

  /** PostgreSQL has no {@code DELETE … LIMIT}, so the subselect bounds the batch. */
  private static final String POSTGRESQL_DELETE_PUBLISHED =
      """
      DELETE FROM outbox_events
       WHERE id IN (
             SELECT id
               FROM outbox_events
              WHERE published_at IS NOT NULL AND published_at <= :cutoff
              LIMIT :batchSize)
      """;

  /** MySQL rejects {@code LIMIT} inside {@code IN (…)} but accepts it on the delete itself. */
  private static final String MYSQL_DELETE_PUBLISHED =
      """
      DELETE FROM outbox_events
       WHERE published_at IS NOT NULL AND published_at <= :cutoff
       ORDER BY published_at
       LIMIT :batchSize
      """;

  private final EntityManager entityManager;
  private final DatabasePlatform platform;

  OutboxEventNativeOperationsImpl(EntityManager entityManager, DatabasePlatform platform) {
    this.entityManager = Objects.requireNonNull(entityManager, "entityManager");
    this.platform = Objects.requireNonNull(platform, "platform");
  }

  @Override
  public int deletePublishedBefore(Instant cutoff, int batchSize) {
    return NativeModifyingQuery.execute(
        entityManager,
        platform.select(POSTGRESQL_DELETE_PUBLISHED, MYSQL_DELETE_PUBLISHED),
        Map.of("cutoff", cutoff, "batchSize", batchSize));
  }
}
