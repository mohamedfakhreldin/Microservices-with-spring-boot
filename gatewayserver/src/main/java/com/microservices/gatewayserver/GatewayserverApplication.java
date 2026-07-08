package com.microservices.gatewayserver;

import java.time.LocalDateTime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GatewayserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayserverApplication.class, args);
	}

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		return builder.routes()
			        .route("accounts_route", r -> r.path("/microservice/accounts/**")
            .filters(f -> f.rewritePath("/microservice/accounts/(?<segment>.*)", "/${segment}").addResponseHeader("X-Response-time", LocalDateTime.now().toString()))
            .uri("lb://ACCOUNTS"))
				.route("loans_route", r -> r.path("/microservice/loans/**")
			        .filters(f -> f.rewritePath("/microservice/loans/(?<segment>.*)", "/${segment}").addResponseHeader("X-Response-time", LocalDateTime.now().toString()))
					.uri("lb://LOANS"))
				.route("cards_route", r -> r.path("/microservice/cards/**")
			        .filters(f -> f.rewritePath("/microservice/cards/(?<segment>.*)", "/${segment}").addResponseHeader("X-Response-time", LocalDateTime.now().toString()))
					.uri("lb://CARDS"))
				.build();
	}
}
