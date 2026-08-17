package com.microservices.eurekaserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class EurekaserverApplicationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(EurekaserverApplication.class)
			.withPropertyValues(
					"spring.cloud.config.enabled=false",
					"eureka.client.enabled=false",
					"spring.main.web-application-type=none",
					"spring.autoconfigure.exclude=org.springframework.cloud.netflix.eureka.server.EurekaServerAutoConfiguration"
			);

	@Test
	void contextLoads() {
		contextRunner.run(context -> {
			assertThat(context).hasNotFailed();
			assertThat(context).hasSingleBean(EurekaserverApplication.class);
		});
	}

}
