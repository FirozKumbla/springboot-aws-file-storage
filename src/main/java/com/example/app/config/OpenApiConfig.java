package com.example.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot AWS File Storage API")
                        .description("REST API for uploading, downloading, listing and deleting files from Amazon S3.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Mohammed Firoz K")
                                .email("firozksd26@gmail.com")));
    }
}
