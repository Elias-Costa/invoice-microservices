package dev.eliascosta.invoice.common.idempotency;

import java.time.Instant;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/**
 * Statements of {@code idempotency_keys} that must be atomic under concurrency and therefore are
 * native SQL, with one version per database (D-074). Exposed through {@link
 * IdempotencyKeyRepository}; Spring Data plugs in {@link IdempotencyKeyNativeOperationsImpl}. Both
 * methods are {@code @Transactional} so they join the caller's transaction or open a read-write
 * one.
 */
public interface IdempotencyKeyNativeOperations {

  /**
   * Claims the key for the calling request in one statement ({@code requisitos.md} §8.9, "INSERT
   * IN_FLIGHT"): inserts a new {@code IN_FLIGHT} row, or takes over an existing row whose {@code
   * expires_at} has passed (an expired key is as good as absent, RN-16). A live row — {@code
   * IN_FLIGHT} or {@code COMPLETED} — is left untouched.
   *
   * @return 1 when the key was claimed, 0 when a live row already exists
   */
  @Transactional
  int claim(
      UUID idempotencyKey,
      String userId,
      String route,
      String requestHash,
      Instant now,
      Instant expiresAt);

  /**
   * Deletes up to {@code batchSize} rows whose {@code expires_at} has passed, served by {@code
   * ix_idempotency_keys_expires}.
   *
   * @return rows deleted in this batch
   */
  @Transactional
  int deleteExpiredBatch(Instant now, int batchSize);
}
