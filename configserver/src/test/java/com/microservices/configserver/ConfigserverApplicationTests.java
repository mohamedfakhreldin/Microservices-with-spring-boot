package com.microservices.configserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ConfigserverApplicationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(ConfigserverApplication.class)
			.withPropertyValues(
					"spring.cloud.config.server.git.uri=file:./",
					"spring.cloud.config.enabled=true",
					"eureka.client.enabled=false",
					"spring.main.web-application-type=none"
			);

	@Test
	void contextLoads() {
		contextRunner.run(context -> {
			assertThat(context).hasNotFailed();
			assertThat(context).hasSingleBean(ConfigserverApplication.class);
		});
	}

}
