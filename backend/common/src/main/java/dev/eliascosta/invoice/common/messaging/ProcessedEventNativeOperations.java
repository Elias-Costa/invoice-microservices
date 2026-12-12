package dev.eliascosta.invoice.common.messaging;

import java.time.Instant;
import java.util.UUID;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Statements of {@code processed_events} that are native SQL, with one version per database
 * (D-074). Exposed through {@link ProcessedEventRepository}; Spring Data plugs in {@link
 * ProcessedEventNativeOperationsImpl}.
 */
public interface ProcessedEventNativeOperations {

  /**
   * Marks the event as processed by the group unless it already is, in one atomic statement. Must
   * run inside the transaction that applies the event's effect ({@link Propagation#MANDATORY}): a
   * rollback then also removes the mark, so a redelivery is processed again; a concurrent delivery
   * of the same event blocks on the primary key until this transaction ends and then sees the mark.
   *
   * @return 1 when the mark was inserted (first delivery), 0 when it already existed (duplicate)
   */
  @Transactional(propagation = Propagation.MANDATORY)
  int insertIfAbsent(UUID eventId, String consumerGroup, String eventType, Instant now);

  /**
   * Deletes up to {@code batchSize} marks processed at or before {@code cutoff} ({@code
   * modelo-de-dados.md} §12: 30 days — the deduplication window). Served by {@code
   * ix_processed_events_processed_at}.
   *
   * @return rows deleted in this batch
   */
  @Transactional
  int deleteProcessedBefore(Instant cutoff, int batchSize);
}
