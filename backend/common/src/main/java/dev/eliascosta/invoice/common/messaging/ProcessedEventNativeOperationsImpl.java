package dev.eliascosta.invoice.common.messaging;

import dev.eliascosta.invoice.common.persistence.DatabasePlatform;
import dev.eliascosta.invoice.common.persistence.NativeModifyingQuery;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * PostgreSQL and MySQL versions of {@link ProcessedEventNativeOperations} (D-074), picked by the
 * {@link DatabasePlatform} of the service's connection. Not {@code final}: the transaction
 * attributes declared on the interface make Spring proxy this bean by subclassing it.
 */
class ProcessedEventNativeOperationsImpl implements ProcessedEventNativeOperations {

  private static final String POSTGRESQL_INSERT_IF_ABSENT =
      """
      INSERT INTO processed_events (event_id, consumer_group, event_type, processed_at)
      VALUES (:eventId, :consumerGroup, :eventType, :now)
      ON CONFLICT (event_id, consumer_group) DO NOTHING
      """;

  /**
   * The no-op assignment keeps the existing mark and reports 0 rows with {@code
   * useAffectedRows=true}. Not {@code INSERT IGNORE}, which would also turn other errors into
   * warnings.
   */
  private static final String MYSQL_INSERT_IF_ABSENT =
      """
      INSERT INTO processed_events (event_id, consumer_group, event_type, processed_at)
      VALUES (:eventId, :consumerGroup, :eventType, :now)
      ON DUPLICATE KEY UPDATE event_id = event_id
      """;

  /** PostgreSQL has no {@code DELETE … LIMIT}, so the subselect bounds the batch. */
  private static final String POSTGRESQL_DELETE_PROCESSED =
      """
      DELETE FROM processed_events
       WHERE (event_id, consumer_group) IN (
             SELECT event_id, consumer_group
               FROM processed_events
              WHERE processed_at <= :cutoff
              LIMIT :batchSize)
      """;

  /** MySQL rejects {@code LIMIT} inside {@code IN (…)} but accepts it on the delete itself. */
  private static final String MYSQL_DELETE_PROCESSED =
      """
      DELETE FROM processed_events
       WHERE processed_at <= :cutoff
       ORDER BY processed_at
       LIMIT :batchSize
      """;

  private final EntityManager entityManager;
  private final DatabasePlatform platform;

  ProcessedEventNativeOperationsImpl(EntityManager entityManager, DatabasePlatform platform) {
    this.entityManager = Objects.requireNonNull(entityManager, "entityManager");
    this.platform = Objects.requireNonNull(platform, "platform");
  }

  @Override
  public int insertIfAbsent(UUID eventId, String consumerGroup, String eventType, Instant now) {
    return NativeModifyingQuery.execute(
        entityManager,
        platform.select(POSTGRESQL_INSERT_IF_ABSENT, MYSQL_INSERT_IF_ABSENT),
        Map.of(
            "eventId", eventId,
            "consumerGroup", consumerGroup,
            "eventType", eventType,
            "now", now));
  }

  @Override
  public int deleteProcessedBefore(Instant cutoff, int batchSize) {
    return NativeModifyingQuery.execute(
        entityManager,
        platform.select(POSTGRESQL_DELETE_PROCESSED, MYSQL_DELETE_PROCESSED),
        Map.of("cutoff", cutoff, "batchSize", batchSize));
  }
}
