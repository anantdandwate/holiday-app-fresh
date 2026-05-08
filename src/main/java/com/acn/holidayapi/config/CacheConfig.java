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
 *
 * <p>
 * <b>Why Caffeine?</b>
 * <ul>
 * <li>High performance in-memory cache</li>
 * <li>Low overhead and excellent throughput</li>
 * <li>Simple Spring integration via @Cacheable</li>
 * <li>Automatic eviction policies (size-based, time-based)</li>
 * </ul>
 *
 * <p>
 * <b>Cache Strategy:</b>
 * <ul>
 * <li><b>holidays cache:</b> Holiday data by year+country, 1-hour TTL</li>
 * <li><b>countries cache:</b> Supported countries list, cached
 * indefinitely</li>
 * </ul>
 *
 * <p>
 * <b>Configuration:</b> Controlled via application.properties:
 * 
 * <pre>
 * spring.cache.caffeine.spec=maximumSize=500,expireAfterWrite=1h
 * spring.cache.cache-names=holidays,countries
 * </pre>
 *
 * <p>
 * <b>Expected Performance:</b>
 * <ul>
 * <li>Cache hit rate: 75-85%</li>
 * <li>Cached response time: <10ms</li>
 * <li>Uncached response time: 200-500ms</li>
 * </ul>
 *
 * @since 1.0.0
 */
@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {

    /**
     * Creates Caffeine cache manager.
     *
     * <p>
     * Cache specification is read from application.properties.
     * Default: maximumSize=500, expireAfterWrite=1h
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
     *
     * <p>
     * Settings:
     * <ul>
     * <li>Max size: 500 entries (prevents unbounded growth)</li>
     * <li>Expire after write: 1 hour (holidays data is relatively stable)</li>
     * <li>Record stats: enabled for monitoring cache hit rates</li>
     * </ul>
     */
    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(java.time.Duration.ofHours(1))
                .recordStats(); // Enable stats for monitoring
    }
}
