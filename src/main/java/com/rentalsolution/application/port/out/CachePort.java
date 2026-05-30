package com.rentalsolution.application.port.out;

import java.time.Duration;
import java.util.Optional;

public interface CachePort {

    void put(String key, Object value, Duration ttl);

    <T> Optional<T> get(String key, Class<T> type);

    void evict(String key);

    void evictByPattern(String pattern);
}
