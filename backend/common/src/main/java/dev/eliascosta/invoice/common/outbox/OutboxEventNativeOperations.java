package dev.eliascosta.invoice.common.outbox;

import java.time.Instant;
import org.springframework.transaction.annotation.Transactional;

/**
 * Statement of {@code outbox_events} that is native SQL with one version per database (D-074).
 * Exposed through {@link OutboxEventRepository}; Spring Data plugs in {@link
 * OutboxEventNativeOperationsImpl}.
 */
public interface OutboxEventNativeOperations {

  /**
   * Deletes up to {@code batchSize} events published at or before {@code cutoff} ({@code
   * modelo-de-dados.md} §12: published for more than 7 days). Pending and abandoned rows are never
   * touched.
   *
   * @return rows deleted in this batch
   */
  @Transactional
  int deletePublishedBefore(Instant cutoff, int batchSize);
}
