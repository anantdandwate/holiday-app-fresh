package com.acn.holidayapi.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Configuration for RestTemplate HTTP client.
 *
 * <p>
 * <b>Why RestTemplate instead of WebClient?</b>
 * <ul>
 * <li>Simpler for synchronous use cases (we're using Spring MVC, not
 * WebFlux)</li>
 * <li>Avoids blocking anti-pattern (WebClient + .block())</li>
 * <li>Perfectly adequate for our API call patterns</li>
 * <li>Easier to test and mock</li>
 * </ul>
 *
 * <p>
 * <b>Configuration:</b>
 * <ul>
 * <li>Connection timeout: 10 seconds (configurable)</li>
 * <li>Read timeout: 30 seconds (configurable)</li>
 * <li>Connection pooling via SimpleClientHttpRequestFactory</li>
 * </ul>
 *
 * @since 1.0.0
 */
@Configuration
@Slf4j
public class RestTemplateConfig {

    @Value("${resttemplate.connection-timeout-ms:10000}")
    private int connectionTimeout;

    @Value("${resttemplate.read-timeout-ms:30000}")
    private int readTimeout;

    /**
     * Creates RestTemplate bean with configured timeouts.
     *
     * @param builder Spring Boot's RestTemplateBuilder with auto-configuration
     * @return configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        log.info("Configuring RestTemplate with connection timeout={}ms, read timeout={}ms",
                connectionTimeout, readTimeout);

        return builder
                .setConnectTimeout(Duration.ofMillis(connectionTimeout))
                .setReadTimeout(Duration.ofMillis(readTimeout))
                .requestFactory(this::clientHttpRequestFactory)
                .build();
    }

    /**
     * Creates request factory with connection pooling.
     *
     * <p>
     * Uses SimpleClientHttpRequestFactory which provides basic
     * connection pooling via HttpURLConnection.
     *
     * @return configured request factory
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectionTimeout);
        factory.setReadTimeout(readTimeout);
        return factory;
    }
}
