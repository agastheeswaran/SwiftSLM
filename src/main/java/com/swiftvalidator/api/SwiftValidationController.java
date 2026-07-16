package com.swiftvalidator.api;

import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.api.ValidationRequest;
import com.swiftvalidator.validation.api.ValidationResponse;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.validation.core.ValidationApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/swift")
public class SwiftValidationController {

    private final ValidationApplicationService validationService;

    public SwiftValidationController(ValidationApplicationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/messages/validate")
    ValidationResponse validate(@Valid @RequestBody ValidationRequest request) {
        return validationService.validate(request);
    }

    @PostMapping("/messages/validate/mt")
    ValidationResponse validateMt(@Valid @RequestBody ValidationRequest request) {
        return validationService.validate(request);
    }

    @PostMapping("/messages/validate/mx")
    ValidationResponse validateMx(@Valid @RequestBody ValidationRequest request) {
        return validationService.validate(request);
    }

    @PostMapping("/messages/validate/batch")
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

    @GetMapping("/validations/{validationId}/errors")
    List<ValidationError> errors(@PathVariable String validationId) {
        return validationService.get(validationId).errors();
    }

    @PostMapping("/validations/{validationId}/revalidate")
    ValidationResponse revalidate(@PathVariable String validationId) {
        return validationService.get(validationId);
    }
}
