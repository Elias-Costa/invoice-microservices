package dev.eliascosta.invoice.sampleintegrity;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Writes one {@code sample_items} row through JPA in a transaction, as a service use case does, and
 * lets any violation reach the shared error handling. No validation on purpose: the database is the
 * only one to reject the row.
 */
@RestController
@RequestMapping("/items")
public class SampleItemController {

  /** When the INSERT reaches the database; Spring translates the violation differently in each. */
  public enum Flush {
    /** {@code saveAndFlush} inside the transaction: translated by the repository proxy. */
    REPOSITORY,
    /**
     * {@code save}, flushed when the transaction commits: translated by the transaction manager.
     */
    COMMIT
  }

  public record SampleItemRequest(long id, @Nullable String code, int quantity) {}

  private final SampleItemRepository repository;
  private final TransactionTemplate transaction;

  SampleItemController(
      SampleItemRepository repository, PlatformTransactionManager transactionManager) {
    this.repository = repository;
    this.transaction = new TransactionTemplate(transactionManager);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  SampleItemRequest create(@RequestBody SampleItemRequest request, @RequestParam Flush flush) {
    SampleItemEntity item = new SampleItemEntity(request.id(), request.code(), request.quantity());
    transaction.executeWithoutResult(
        status -> {
          switch (flush) {
            case REPOSITORY -> repository.saveAndFlush(item);
            case COMMIT -> repository.save(item);
          }
        });
    return request;
  }
}
