package com.microservices.gatewayserver;

import java.time.Duration;
import java.time.LocalDateTime;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import reactor.core.publisher.Mono;

@SpringBootApplication
public class GatewayserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayserverApplication.class, args);
	}

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		return builder.routes()
			.route("accounts_route", r -> r.path("/microservice/accounts/**")
				.filters(f -> f.rewritePath("/microservice/accounts/(?<segment>.*)", "/${segment}")
						.addResponseHeader("X-Response-time", LocalDateTime.now().toString())
						.circuitBreaker(config -> config.setName("accountsCircuitBreaker")
								.setFallbackUri("forward:/fallback")))
						// .retry(retryConfig -> retryConfig.setRetries(3)
						// 		.setMethods(HttpMethod.GET)
						// 		.setStatuses(HttpStatus.BAD_GATEWAY, HttpStatus.GATEWAY_TIMEOUT)
						// 		.setBackoff(Duration.ofMillis(100), Duration.ofMillis(1000), 2, true))
						
						
				.uri("lb://ACCOUNTS"))
			.route("loans_route", r -> r.path("/microservice/loans/**")
				.filters(f -> f.rewritePath("/microservice/loans/(?<segment>.*)", "/${segment}")
						.addResponseHeader("X-Response-time", LocalDateTime.now().toString())
						.requestRateLimiter(config -> config.setRateLimiter(redisRateLimiter())
								.setKeyResolver(userKeyResolver()))
						.retry(retryConfig -> retryConfig.setRetries(3)
								.setMethods(HttpMethod.GET)
								.setBackoff(Duration.ofMillis(100), Duration.ofMillis(1000), 2, true)))
				.uri("lb://LOANS"))
			.route("cards_route", r -> r.path("/microservice/cards/**")
				.filters(f -> f.rewritePath("/microservice/cards/(?<segment>.*)", "/${segment}")
						.addResponseHeader("X-Response-time", LocalDateTime.now().toString())
						.retry(retryConfig -> retryConfig.setRetries(3)
								.setMethods(HttpMethod.GET)
								.setBackoff(Duration.ofMillis(100), Duration.ofMillis(1000), 2, true)))
				.uri("lb://CARDS"))
			.build();
	}
	@Bean
	public Customizer<Resilience4JCircuitBreakerFactory> circuitBreakerFactory() {
		return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
				.circuitBreakerConfig(CircuitBreakerConfig.ofDefaults())
				.timeLimiterConfig(TimeLimiterConfig.custom().timeoutDuration(Duration.ofSeconds(5)).build())
				.build());
	}
@Bean
public RedisRateLimiter redisRateLimiter() {
	return new RedisRateLimiter(1,1,1);
}
@Bean
KeyResolver userKeyResolver() {
	return exchange -> Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst("user")).defaultIfEmpty("unknown");
}
}
