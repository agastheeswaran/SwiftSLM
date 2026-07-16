package com.swiftvalidator.linkage;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SettlementLinkageService {

    private final List<SettlementLinkage> linkages = new ArrayList<>();

    public synchronized SettlementLinkage link(String instructionReference, String linkedReference, String relationship) {
        SettlementLinkage linkage = new SettlementLinkage(instructionReference, linkedReference, relationship, "LINKED");
        linkages.add(linkage);
        return linkage;
    }

    public synchronized List<SettlementLinkage> findByInstruction(String reference) {
        return linkages.stream().filter(link -> link.instructionReference().equals(reference)).toList();
    }

    public synchronized List<SettlementLinkage> list() {
        return List.copyOf(linkages);
    }
}
