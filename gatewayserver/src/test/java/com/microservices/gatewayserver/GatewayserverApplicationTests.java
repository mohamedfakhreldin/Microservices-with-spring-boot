package com.microservices.gatewayserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cloud.gateway.route.RouteLocator;

class GatewayserverApplicationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(GatewayserverApplication.class)
			.withPropertyValues(
					"spring.main.web-application-type=reactive",
					"spring.cloud.config.enabled=false",
					"eureka.client.enabled=false",
					"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration,org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration",
					"spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost/test"
			);

	@Test
	void contextLoads() {
		contextRunner.run(context -> {
			assertThat(context).hasNotFailed();
			assertThat(context).hasSingleBean(RouteLocator.class);
		});
	}

}
