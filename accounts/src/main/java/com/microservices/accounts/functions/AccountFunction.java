package com.microservices.accounts.functions;

import java.util.function.Consumer;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.microservices.accounts.dto.AccountMsgDto;

@Component
public class AccountFunction {
    private static final Logger logger = LoggerFactory.getLogger(AccountFunction.class);
    
    @Bean
    public Consumer<AccountMsgDto> sendCommunication() {
        return (msg) -> {
            logger.debug("Sending communication to " + msg.mobileNumber());
        };
    }
    
    @Bean
    public Consumer<AccountMsgDto> updateCommunication() {
        return (msg) -> {
            logger.debug("Updating communication for " + msg.mobileNumber());
        };
    }
}
