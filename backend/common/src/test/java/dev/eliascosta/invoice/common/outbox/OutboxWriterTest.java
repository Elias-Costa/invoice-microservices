package dev.eliascosta.invoice.common.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.eliascosta.invoice.common.event.EventEnvelope;
import dev.eliascosta.invoice.common.event.EventEnvelopeCodec;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

/** Creation order of the outbox rows (D-103), with a clock under the control of the test. */
class OutboxWriterTest {

  private static final Instant NOW = Instant.parse("2026-12-15T12:00:00.123456789Z");
  private static final Instant NOW_IN_MICROS = Instant.parse("2026-12-15T12:00:00.123456Z");

  private final OutboxEventRepository repository = mock(OutboxEventRepository.class);
  private final Clock clock = mock(Clock.class);
  private final JsonMapper mapper = JsonMapper.builder().build();
  private final OutboxWriter writer =
      new OutboxWriter(repository, new EventEnvelopeCodec(mapper), mapper, clock);

  @BeforeEach
  void openTransaction() {
    TransactionSynchronizationManager.setActualTransactionActive(true);
  }

  @AfterEach
  void closeTransaction() {
    TransactionSynchronizationManager.clear();
  }

  @Test
  void givesIncreasingCreationTimesToEventsWrittenInTheSameClockTick() {
    when(clock.instant()).thenReturn(NOW);

    write(3);

    assertThat(createdAt())
        .containsExactly(
            NOW_IN_MICROS, NOW_IN_MICROS.plusNanos(1_000), NOW_IN_MICROS.plusNanos(2_000));
  }

  @Test
  void keepsTheOrderWhenTheClockGoesBackAndFollowsItAgainAfterwards() {
    Instant later = NOW_IN_MICROS.plusSeconds(10);
    when(clock.instant()).thenReturn(NOW_IN_MICROS, NOW_IN_MICROS.minusSeconds(5), later);

    write(3);

    assertThat(createdAt()).containsExactly(NOW_IN_MICROS, NOW_IN_MICROS.plusNanos(1_000), later);
  }

  private void write(int events) {
    for (int event = 0; event < events; event++) {
      UUID id = UUID.randomUUID();
      writer.write(
          "sample.orders",
          "key",
          "Order",
          id,
          EventEnvelope.of("sample.order-placed", "sample-service", id.toString(), Map.of()));
    }
  }

  private List<Instant> createdAt() {
    var rows = ArgumentCaptor.forClass(OutboxEventEntity.class);
    verify(repository, atLeastOnce()).save(rows.capture());
    return rows.getAllValues().stream().map(OutboxEventEntity::getCreatedAt).toList();
  }
}
