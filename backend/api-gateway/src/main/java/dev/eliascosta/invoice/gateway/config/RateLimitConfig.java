package dev.eliascosta.invoice.gateway.config;

import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
}
