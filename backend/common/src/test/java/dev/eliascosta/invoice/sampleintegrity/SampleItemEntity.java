package dev.eliascosta.invoice.sampleintegrity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.jspecify.annotations.Nullable;

/**
 * Row of {@code sample_items} ({@code db/sample_items.sql}). The mapping declares no constraint on
 * purpose: every violation must come from the database, as when a constraint is not pre-checked by
 * the application (D-011).
 */
@Entity
@Table(name = "sample_items")
public class SampleItemEntity {

  @Id
  @Column(name = "id")
  private Long id;

  @Column(name = "code", length = 30)
  private @Nullable String code;

  @Column(name = "quantity")
  private int quantity;

  /** JPA only. */
  protected SampleItemEntity() {}

  SampleItemEntity(long id, @Nullable String code, int quantity) {
    this.id = id;
    this.code = code;
    this.quantity = quantity;
  }

  public Long getId() {
    return id;
  }

  public @Nullable String getCode() {
    return code;
  }

  public int getQuantity() {
    return quantity;
  }
}
