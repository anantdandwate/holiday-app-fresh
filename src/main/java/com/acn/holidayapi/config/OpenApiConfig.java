package com.acn.holidayapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI configuration.
 */
@Configuration
public class OpenApiConfig {

        @Value("${spring.application.name:holiday-api-fresh}")
        private String applicationName;

        /**
         * Configures OpenAPI documentation.
         *
         * @return OpenAPI configuration
         */
        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                                .info(apiInfo())
                                .servers(List.of(
                                                new Server().url("http://localhost:8080")
                                                                .description("Local Development"),
                                                new Server().url("/").description("Current Environment")));
        }

        /**
         * API metadata information.
         */
        private Info apiInfo() {
                return new Info()
                                .title("Holiday API")
                                .version("1.0.0")
                                .description("""
                                                Holiday API for querying public holidays.

                                                Data source: https://date.nager.at/Api
                                                """)
                                .contact(new Contact()
                                                .name("API Support")
                                                .email("support@example.com")
                                                .url("https://github.com/your-repo"))
                                .license(new License()
                                                .name("MIT License")
                                                .url("https://opensource.org/licenses/MIT"));
        }
}
