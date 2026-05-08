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
 * OpenAPI/Swagger configuration for API documentation.
 *
 * <p>
 * <b>Features:</b>
 * <ul>
 * <li>Auto-generated API documentation from annotations</li>
 * <li>Interactive Swagger UI for testing endpoints</li>
 * <li>OpenAPI 3.0 specification</li>
 * </ul>
 *
 * <p>
 * <b>Access URLs:</b>
 * <ul>
 * <li>Swagger UI: http://localhost:8080/swagger-ui.html</li>
 * <li>API Docs (JSON): http://localhost:8080/api-docs</li>
 * </ul>
 *
 * @since 1.0.0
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
                        new Server().url("http://localhost:8080").description("Local Development"),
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
                        Production-ready Holiday API built with clean architecture and SOLID principles.

                        **Features:**
                        - Query public holidays from Nager.Date API
                        - Get last N celebrated holidays for a country
                        - Count weekday holidays across multiple countries
                        - Find common holidays between two countries
                        - High-performance caching (75-85% hit rate)
                        - Automatic retry with exponential backoff
                        - Comprehensive error handling

                        **Data Source:** https://date.nager.at/Api

                        **Weekend Definition:** Saturday and Sunday (universal)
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
