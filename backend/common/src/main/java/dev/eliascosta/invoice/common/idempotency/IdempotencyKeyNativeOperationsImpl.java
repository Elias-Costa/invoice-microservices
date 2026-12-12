package dev.eliascosta.invoice.common.idempotency;

import dev.eliascosta.invoice.common.persistence.DatabasePlatform;
import dev.eliascosta.invoice.common.persistence.NativeModifyingQuery;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * PostgreSQL and MySQL versions of {@link IdempotencyKeyNativeOperations} (D-074), picked by the
 * {@link DatabasePlatform} of the service's connection. Not {@code final}: the transaction
 * attributes declared on the interface make Spring proxy this bean by subclassing it.
 */
class IdempotencyKeyNativeOperationsImpl implements IdempotencyKeyNativeOperations {

  /** {@code ON CONFLICT … DO UPDATE … WHERE}: the update runs only for an expired row. */
  private static final String POSTGRESQL_CLAIM =
      """
      INSERT INTO idempotency_keys
          (idempotency_key, user_id, route, request_hash, state,
           response_status, response_body, response_headers, created_at, expires_at)
      VALUES (:key, :userId, :route, :requestHash, 'IN_FLIGHT',
              NULL, NULL, NULL, :now, :expiresAt)
      ON CONFLICT (idempotency_key, user_id) DO UPDATE
         SET route = EXCLUDED.route,
             request_hash = EXCLUDED.request_hash,
             state = 'IN_FLIGHT',
             response_status = NULL,
             response_body = NULL,
             response_headers = NULL,
             created_at = EXCLUDED.created_at,
             expires_at = EXCLUDED.expires_at
       WHERE idempotency_keys.expires_at <= EXCLUDED.created_at
      """;

  /**
   * {@code ON DUPLICATE KEY UPDATE} has no {@code WHERE}: every column keeps its value unless the
   * row expired. MySQL applies the assignments left to right, so {@code expires_at} goes last and
   * the conditions before it still read the old value. Reports 1 (inserted), 2 (expired row taken
   * over) or 0 (live row kept) with {@code useAffectedRows=true}.
   */
  private static final String MYSQL_CLAIM =
      """
      INSERT INTO idempotency_keys
          (idempotency_key, user_id, route, request_hash, state,
           response_status, response_body, response_headers, created_at, expires_at)
      VALUES (:key, :userId, :route, :requestHash, 'IN_FLIGHT',
              NULL, NULL, NULL, :now, :expiresAt) AS new
      ON DUPLICATE KEY UPDATE
          route = IF(idempotency_keys.expires_at <= new.created_at,
                     new.route, idempotency_keys.route),
          request_hash = IF(idempotency_keys.expires_at <= new.created_at,
                            new.request_hash, idempotency_keys.request_hash),
          state = IF(idempotency_keys.expires_at <= new.created_at,
                     new.state, idempotency_keys.state),
          response_status = IF(idempotency_keys.expires_at <= new.created_at,
                               NULL, idempotency_keys.response_status),
          response_body = IF(idempotency_keys.expires_at <= new.created_at,
                             NULL, idempotency_keys.response_body),
          response_headers = IF(idempotency_keys.expires_at <= new.created_at,
                                NULL, idempotency_keys.response_headers),
          created_at = IF(idempotency_keys.expires_at <= new.created_at,
                          new.created_at, idempotency_keys.created_at),
          expires_at = IF(idempotency_keys.expires_at <= new.created_at,
                          new.expires_at, idempotency_keys.expires_at)
      """;

  /** PostgreSQL has no {@code DELETE … LIMIT}, so the subselect bounds the batch. */
  private static final String POSTGRESQL_DELETE_EXPIRED =
      """
      DELETE FROM idempotency_keys
       WHERE (idempotency_key, user_id) IN (
             SELECT idempotency_key, user_id
               FROM idempotency_keys
              WHERE expires_at <= :now
              LIMIT :batchSize)
      """;

  /** MySQL rejects {@code LIMIT} inside {@code IN (…)} but accepts it on the delete itself. */
  private static final String MYSQL_DELETE_EXPIRED =
      """
      DELETE FROM idempotency_keys
       WHERE expires_at <= :now
       ORDER BY expires_at
       LIMIT :batchSize
      """;

  private final EntityManager entityManager;
  private final DatabasePlatform platform;

  IdempotencyKeyNativeOperationsImpl(EntityManager entityManager, DatabasePlatform platform) {
    this.entityManager = Objects.requireNonNull(entityManager, "entityManager");
    this.platform = Objects.requireNonNull(platform, "platform");
  }

  @Override
  public int claim(
      UUID idempotencyKey,
      String userId,
      String route,
      String requestHash,
      Instant now,
      Instant expiresAt) {
    int rows =
        NativeModifyingQuery.execute(
            entityManager,
            platform.select(POSTGRESQL_CLAIM, MYSQL_CLAIM),
            Map.of(
                "key", idempotencyKey,
                "userId", userId,
                "route", route,
                "requestHash", requestHash,
                "now", now,
                "expiresAt", expiresAt));
    // MySQL reports 2 for an expired row taken over; the contract is 1 for any successful claim.
    return rows > 0 ? 1 : 0;
  }

  @Override
  public int deleteExpiredBatch(Instant now, int batchSize) {
    return NativeModifyingQuery.execute(
        entityManager,
        platform.select(POSTGRESQL_DELETE_EXPIRED, MYSQL_DELETE_EXPIRED),
        Map.of("now", now, "batchSize", batchSize));
  }
}
