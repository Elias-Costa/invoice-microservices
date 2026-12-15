package dev.eliascosta.invoice.gateway.config;

import java.net.InetSocketAddress;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import reactor.core.publisher.Mono;

@Configuration(proxyBeanMethods = false)
class RateLimitConfig {

  /**
   * Counts requests per client address (D-093): the last {@code X-Forwarded-For} entry, written by
   * the frontend's Nginx, or the connection address without that header. Earlier entries come from
   * the client and are ignored, so forging them does not give a new allowance.
   */
  @Bean
  KeyResolver clientIpKeyResolver() {
    var addressResolver = XForwardedRemoteAddressResolver.maxTrustedIndex(1);
    return exchange ->
        Mono.justOrEmpty(addressResolver.resolve(exchange)).map(InetSocketAddress::getHostString);
  }

  /**
   * Replaces the template of the same name that Spring Boot would create. The limit is the time to
   * connect plus the time of one command (D-094, D-102).
   */
  @Bean
  ReactiveStringRedisTemplate reactiveStringRedisTemplate(
      ReactiveRedisConnectionFactory connectionFactory,
      @Value("${spring.data.redis.connect-timeout}") Duration connectTimeout,
      @Value("${spring.data.redis.timeout}") Duration commandTimeout) {
    return new TimeLimitedRedisTemplate(connectionFactory, connectTimeout.plus(commandTimeout));
  }
}
