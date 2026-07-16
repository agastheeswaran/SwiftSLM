package com.swiftvalidator.reference;

import com.swiftvalidator.audit.AuditService;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ReferenceDataService {

    private final AuditService auditService;
    private final Map<String, Set<String>> sets = new LinkedHashMap<>();

    public ReferenceDataService(AuditService auditService) {
        this.auditService = auditService;
        sets.put("CURRENCY", Set.of("USD", "EUR", "GBP", "JPY", "INR"));
        sets.put("SETTLEMENT_STATUS", Set.of("PEND", "SETT", "FAIL", "CAND"));
    }

    public synchronized void upsert(String setName, Set<String> values, String actor) {
        sets.put(setName, Set.copyOf(values));
        auditService.record("REFERENCE_DATA_UPSERTED", "REFERENCE_DATA", setName, actor, "SUCCESS", "values=" + values.size());
    }

    public synchronized boolean contains(String setName, String value) {
        return sets.getOrDefault(setName, Set.of()).contains(value);
    }

    public synchronized Map<String, Set<String>> list() {
        return Map.copyOf(sets);
    }
}
