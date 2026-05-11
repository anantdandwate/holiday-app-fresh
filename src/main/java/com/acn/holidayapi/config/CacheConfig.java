package com.acn.holidayapi.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache configuration using Caffeine.
 */
@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {

    /**
     * Creates Caffeine cache manager.
     *
     * @return configured cache manager
     */
    @Bean
    public CacheManager cacheManager() {
        log.info("Initializing Caffeine cache manager");

        CaffeineCacheManager cacheManager = new CaffeineCacheManager("holidays", "countries");
        cacheManager.setCaffeine(caffeineCacheBuilder());

        log.info("Cache manager initialized for caches: holidays, countries");
        return cacheManager;
    }

    /**
     * Configures Caffeine cache builder.
     */
    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(java.time.Duration.ofHours(1))
                .recordStats(); // Enable stats for monitoring
    }
}
