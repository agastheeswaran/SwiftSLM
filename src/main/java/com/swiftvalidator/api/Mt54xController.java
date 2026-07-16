package com.swiftvalidator.api;

import com.swiftvalidator.linkage.SettlementLinkage;
import com.swiftvalidator.linkage.SettlementLinkageService;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.validation.api.ValidationRequest;
import com.swiftvalidator.validation.api.ValidationResponse;
import com.swiftvalidator.validation.core.ValidationApplicationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/swift/mt54x")
public class Mt54xController {

    private final ValidationApplicationService validationService;
    private final SettlementLinkageService linkageService;

    public Mt54xController(ValidationApplicationService validationService, SettlementLinkageService linkageService) {
        this.validationService = validationService;
        this.linkageService = linkageService;
    }

    @PostMapping("/validate")
    ValidationResponse validate(@RequestBody ValidationRequest request) {
        return validationService.validate(request);
    }

    @PostMapping("/validate/batch")
    List<ValidationResponse> validateBatch(@RequestBody List<ValidationRequest> requests) {
        return requests.stream().map(validationService::validate).toList();
    }

    @GetMapping("/validations/{validationId}")
    ValidationResponse get(@PathVariable String validationId) {
        return validationService.get(validationId);
    }

    @GetMapping("/validations")
    PageResponse<ValidationResponse> list(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(validationService.list(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "validatedAt,desc" : sort, ValidationResponse::validationId);
    }

    @GetMapping("/validations/{validationId}/linkages")
    List<SettlementLinkage> linkages(@PathVariable String validationId) {
        return linkageService.list();
    }

    @PostMapping("/validations/{validationId}/revalidate")
    ValidationResponse revalidate(@PathVariable String validationId) {
        return validationService.get(validationId);
    }

    @GetMapping("/instructions/{reference}/confirmations")
    List<SettlementLinkage> confirmations(@PathVariable String reference) {
        return linkageService.findByInstruction(reference);
    }

    @GetMapping("/instructions/{reference}/status-advices")
    List<SettlementLinkage> statusAdvices(@PathVariable String reference) {
        return linkageService.findByInstruction(reference);
    }
}
