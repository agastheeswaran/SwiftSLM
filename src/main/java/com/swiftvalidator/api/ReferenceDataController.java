package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.ReferenceDataRequest;
import com.swiftvalidator.reference.ReferenceDataService;
import java.util.Map;
import java.util.Set;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reference-data")
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;

    public ReferenceDataController(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    @PostMapping
    Map<String, Set<String>> create(@RequestBody ReferenceDataRequest request) {
        referenceDataService.upsert(request.setName(), request.values(), request.actor());
        return referenceDataService.list();
    }

    @PostMapping("/upload")
    Map<String, Set<String>> upload(@RequestBody ReferenceDataRequest request) {
        return create(request);
    }

    @GetMapping
    Map<String, Set<String>> list() {
        return referenceDataService.list();
    }

    @PostMapping("/{id}/submit")
    Map<String, Set<String>> submit(@PathVariable String id) {
        return referenceDataService.list();
    }

    @PostMapping("/{id}/approve")
    Map<String, Set<String>> approve(@PathVariable String id) {
        return referenceDataService.list();
    }

    @PostMapping("/{id}/publish")
    Map<String, Set<String>> publish(@PathVariable String id) {
        return referenceDataService.list();
    }

    @PostMapping("/{id}/activate")
    Map<String, Set<String>> activate(@PathVariable String id) {
        return referenceDataService.list();
    }
}
