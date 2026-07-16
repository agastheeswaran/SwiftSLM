package com.swiftvalidator.duplicate;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DuplicateDetectionService {

    private final Map<String, OffsetDateTime> seen = new LinkedHashMap<>();
    private final Duration window = Duration.ofHours(1);

    public synchronized boolean isDuplicate(String key) {
        OffsetDateTime now = OffsetDateTime.now();
        seen.entrySet().removeIf(entry -> entry.getValue().plus(window).isBefore(now));
        boolean duplicate = seen.containsKey(key);
        seen.putIfAbsent(key, now);
        return duplicate;
    }

    public synchronized int size() {
        return seen.size();
    }
}
