package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.ModelRegistrationRequest;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.model.ModelRegistryService;
import com.swiftvalidator.model.RegisteredModel;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/models")
public class ModelManagementController {

    private final ModelRegistryService modelRegistryService;

    public ModelManagementController(ModelRegistryService modelRegistryService) {
        this.modelRegistryService = modelRegistryService;
    }

    @PostMapping
    RegisteredModel create(@RequestBody ModelRegistrationRequest request) {
        return modelRegistryService.register(request.modelName(), request.modelVersion(), request.checksum(), request.actor());
    }

    @GetMapping
    PageResponse<RegisteredModel> list(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(modelRegistryService.list(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "modelName,asc" : sort, RegisteredModel::modelName);
    }

    @GetMapping("/{id}")
    RegisteredModel get(@PathVariable String id) {
        return modelRegistryService.require(id);
    }

    @PostMapping("/{id}/submit")
    RegisteredModel submit(@PathVariable String id) {
        return modelRegistryService.transition(id, "SUBMITTED");
    }

    @PostMapping("/{id}/approve")
    RegisteredModel approve(@PathVariable String id) {
        return modelRegistryService.transition(id, "APPROVED");
    }

    @PostMapping("/{id}/activate")
    RegisteredModel activate(@PathVariable String id) {
        return modelRegistryService.transition(id, "ACTIVE");
    }

    @PostMapping("/{id}/deactivate")
    RegisteredModel deactivate(@PathVariable String id) {
        return modelRegistryService.transition(id, "INACTIVE");
    }

    @PostMapping("/{id}/rollback")
    RegisteredModel rollback(@PathVariable String id) {
        return modelRegistryService.transition(id, "ACTIVE");
    }

    @GetMapping("/active")
    RegisteredModel active() {
        return modelRegistryService.active();
    }
}
