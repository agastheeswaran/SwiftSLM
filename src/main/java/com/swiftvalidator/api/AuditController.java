package com.swiftvalidator.api;

import com.swiftvalidator.audit.AuditEvent;
import com.swiftvalidator.audit.AuditService;
import com.swiftvalidator.api.dto.PageResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-events")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    PageResponse<AuditEvent> list(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(auditService.list(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "timestamp,desc" : sort, AuditEvent::eventId);
    }
}
