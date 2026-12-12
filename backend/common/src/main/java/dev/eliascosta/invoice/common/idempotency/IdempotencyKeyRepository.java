package dev.eliascosta.invoice.common.idempotency;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Access to {@code idempotency_keys}. The state transitions that must be atomic under concurrency
 * are native statements with one version per database, in {@link IdempotencyKeyNativeOperations};
 * reads and completion go through the entity. Modifying queries are {@code @Transactional} so they
 * join the caller's transaction or open a read-write one (otherwise they would inherit the
 * read-only default of {@code SimpleJpaRepository}).
 */
public interface IdempotencyKeyRepository
    extends JpaRepository<IdempotencyKeyEntity, IdempotencyKeyId>, IdempotencyKeyNativeOperations {

  /**
   * Removes the row claimed by the calling request after a 5xx response or an unhandled exception
   * ({@code modelo-de-dados.md} §6.3: the client may resend with the same key). Guarded by {@code
   * state = 'IN_FLIGHT'} so a completed row is never deleted by mistake. Same SQL on PostgreSQL and
   * MySQL.
   *
   * @return 1 when the in-flight row was removed, 0 otherwise
   */
  @Transactional
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      value =
          """
          DELETE FROM idempotency_keys
           WHERE idempotency_key = :key AND user_id = :userId AND state = 'IN_FLIGHT'
          """,
      nativeQuery = true)
  int release(@Param("key") UUID idempotencyKey, @Param("userId") String userId);
}
