package com.microservices.gatewayserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.boot.webflux.autoconfigure.WebFluxProperties;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ServerCodecConfigurer;

class GatewayserverApplicationTests {

    @Configuration(proxyBeanMethods = false)
    static class GatewayTestConfig {
        @Bean
        WebFluxProperties webFluxProperties() {
            return new WebFluxProperties();
        }

        @Bean
        ServerProperties serverProperties() {
            return new ServerProperties();
        }

        @Bean
        ServerCodecConfigurer serverCodecConfigurer() {
            return ServerCodecConfigurer.create();
        }
    }

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(GatewayserverApplication.class, GatewayTestConfig.class)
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
            // Verify context started without errors
            assertThat(context).hasNotFailed();

            // Verify specific route locator beans are present
            assertThat(context).hasBean("customRouteLocator");
            assertThat(context).hasBean("routeDefinitionRouteLocator");
            assertThat(context).hasBean("cachedCompositeRouteLocator");

            // Access the underlying application context to assert on bean collections safely
            assertThat(context.getSourceApplicationContext().getBeansOfType(RouteLocator.class))
                    .hasSizeGreaterThanOrEqualTo(3);
        });
    }

}