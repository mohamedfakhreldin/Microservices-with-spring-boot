package com.microservices.loans;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class LoansApplicationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(LoansApplication.class)
			.withPropertyValues(
					"spring.cloud.config.enabled=false",
					"eureka.client.enabled=false",
					"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration,org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration,org.springframework.cloud.stream.config.BindingServiceConfiguration,org.springframework.cloud.bus.BusStreamAutoConfiguration,org.springframework.cloud.bus.BusAutoConfiguration,org.springframework.cloud.bus.BusShutdownAutoConfiguration"
			);

	@Test
	void contextLoads() {
		contextRunner.run(context -> {
			assertThat(context).hasNotFailed();
			assertThat(context).hasSingleBean(LoansApplication.class);
		});
	}
}
