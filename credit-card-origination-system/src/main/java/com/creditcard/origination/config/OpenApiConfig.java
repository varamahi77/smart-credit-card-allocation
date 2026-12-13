package com.creditcard.origination.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI creditCardOriginationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Automated Credit Card Origination System API")
                        .description("REST API for submitting credit card applications, automated eligibility assessment, virtual card issuance, and secure BCrypt PIN activation.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Credit Card Origination Engineering")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8092")
                                .description("Local / Docker Host Server")
                ));
    }
}
