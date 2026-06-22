package com.jobtracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Job Application Tracker API")
                        .description("Track your job applications, monitor pipeline stages, and get dashboard insights. Built with Spring Boot + Redis.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Chenchu Santhiswaroop")
                                .url("https://github.com/santhi-swaroop")
                        )
                );
    }
}