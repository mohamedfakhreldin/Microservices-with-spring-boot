package com.microservices.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cloud.stream.function.StreamBridge;

import io.opentelemetry.api.trace.Tracer;

class AccountsApplicationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(AccountsApplication.class)
			.withBean(StreamBridge.class, () -> mock(StreamBridge.class))
			.withBean(Tracer.class, () -> mock(Tracer.class))
			.withPropertyValues(
					"spring.cloud.config.enabled=false",
					"eureka.client.enabled=false",
					"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration,org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration,org.springframework.cloud.stream.config.BindingServiceConfiguration,org.springframework.cloud.bus.BusStreamAutoConfiguration,org.springframework.cloud.bus.BusAutoConfiguration,org.springframework.cloud.bus.BusShutdownAutoConfiguration"
			);

	@Test
	void contextLoads() {
		contextRunner.run(context -> {
			assertThat(context).hasNotFailed();
			assertThat(context).hasSingleBean(AccountsApplication.class);
		});
	}

}
