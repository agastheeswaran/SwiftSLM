package com.swiftvalidator.integration;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RedisCacheFacade {

    private final Map<String, String> cache = new LinkedHashMap<>();

    public synchronized void put(String key, String value, Duration ttl) {
        cache.put(key, value);
    }

    public synchronized String get(String key) {
        return cache.get(key);
    }

    public synchronized void evict(String key) {
        cache.remove(key);
    }
}
