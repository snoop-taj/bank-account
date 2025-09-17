package com.financial.bank.account.service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.web.reactive.config.EnableWebFlux;
//import reactor.tools.agent.ReactorDebugAgent;

@SpringBootApplication
@EnableWebFlux
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "Bank Account Demo", version = "1.0", description = "Documentation APIs v1.0"))
public class BankAccountApplication {

	public static void main(String[] args) {
//		ReactorDebugAgent.init();
//		ReactorDebugAgent.processExistingClasses();
		SpringApplication.run(BankAccountApplication.class, args);
	}

}
