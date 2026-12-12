package dev.eliascosta.invoice.sampleintegrity;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository of {@link SampleItemEntity}, the write path of the services' adapters. */
public interface SampleItemRepository extends JpaRepository<SampleItemEntity, Long> {}
