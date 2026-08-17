package com.microservices.messegebroker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.microservices.messegebroker.dto.AccountMsgDto;
import com.microservices.messegebroker.functions.MessageFunction;

class MessegebrokerApplicationTests {

	@Test
	void emailFunction_shouldReturnMessagePayload() {
		MessageFunction messageFunction = new MessageFunction();
		Function<AccountMsgDto, AccountMsgDto> emailFunction = messageFunction.email();
		AccountMsgDto payload = new AccountMsgDto("john@example.com", 123456L, "John Doe", "1234567890");

		AccountMsgDto result = emailFunction.apply(payload);

		assertNotNull(result);
		assertEquals(payload, result);
	}

	@Test
	void smsFunction_shouldReturnAccountNumber() {
		MessageFunction messageFunction = new MessageFunction();
		Function<AccountMsgDto, Long> smsFunction = messageFunction.sms();
		AccountMsgDto payload = new AccountMsgDto("john@example.com", 123456L, "John Doe", "1234567890");

		Long result = smsFunction.apply(payload);

		assertEquals(123456L, result);
	}

}
