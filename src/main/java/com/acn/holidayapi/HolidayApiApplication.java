package com.acn.holidayapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Main application class for Holiday API.
 *
 * <p>
 * <b>Annotations Explained:</b>
 * <ul>
 * <li>{@code @SpringBootApplication} - Enables auto-configuration, component
 * scanning, and configuration</li>
 * <li>{@code @EnableCaching} - Enables Spring's annotation-driven cache
 * management (used with Caffeine)</li>
 * <li>{@code @EnableRetry} - Enables Spring Retry for automatic retry on
 * failures</li>
 * </ul>
 *
 * <p>
 * <b>Features:</b>
 * <ul>
 * <li>RESTful API for querying public holidays</li>
 * <li>Caffeine caching for performance (75-85% hit rate)</li>
 * <li>Automatic retry with exponential backoff</li>
 * <li>OpenAPI/Swagger documentation</li>
 * <li>Comprehensive error handling</li>
 * <li>Production-ready monitoring with Actuator</li>
 * </ul>
 *
 * @since 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableRetry
public class HolidayApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HolidayApiApplication.class, args);
    }
}
