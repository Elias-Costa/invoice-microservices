package dev.eliascosta.invoice.gateway.config;

import java.time.Duration;
import java.util.List;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

/**
 * Bounds how long the rate limiter waits for Redis, connection included (D-102).
 *
 * <p>The Redis timeouts are not enough while there is no connection: Lettuce's connection factory
 * opens the first one synchronously and one caller at a time, and resolving the host name of a
 * stopped container takes seconds. On the threads that serve HTTP, that would stall the whole
 * Gateway. Here the script runs on other threads and fails after the limit, and {@code
 * RedisRateLimiter} answers a failure by letting the request through (D-094).
 */
class TimeLimitedRedisTemplate extends ReactiveStringRedisTemplate {

  private final Duration limit;

  TimeLimitedRedisTemplate(ReactiveRedisConnectionFactory connectionFactory, Duration limit) {
    super(connectionFactory);
    this.limit = limit;
  }

  @Override
  public <T> Flux<T> execute(RedisScript<T> script, List<String> keys, List<?> args) {
    return super.execute(script, keys, args)
        .subscribeOn(Schedulers.boundedElastic())
        .timeout(limit);
  }
}
