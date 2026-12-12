package dev.eliascosta.invoice.common.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Access to {@code processed_events}. The deduplication mark and the cleanup are native statements
 * with one version per database, in {@link ProcessedEventNativeOperations}.
 */
public interface ProcessedEventRepository
    extends JpaRepository<ProcessedEventEntity, ProcessedEventId>, ProcessedEventNativeOperations {}
