package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.SchemaRegistrationRequest;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.mx.RegisteredSchema;
import com.swiftvalidator.mx.SchemaRegistryService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/schemas")
public class SchemaRegistryController {

    private final SchemaRegistryService schemaRegistryService;

    public SchemaRegistryController(SchemaRegistryService schemaRegistryService) {
        this.schemaRegistryService = schemaRegistryService;
    }

    @PostMapping
    RegisteredSchema create(@RequestBody SchemaRegistrationRequest request) {
        return schemaRegistryService.register(request.messageIdentifier(), request.version(), request.namespace(), request.xsdContent(), request.uploadedBy());
    }

    @GetMapping
    PageResponse<RegisteredSchema> list(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(schemaRegistryService.list(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "messageIdentifier,asc" : sort, RegisteredSchema::messageIdentifier);
    }

    @GetMapping("/{id}")
    RegisteredSchema get(@PathVariable String id) {
        return schemaRegistryService.require(id);
    }

    @PostMapping("/{id}/approve")
    RegisteredSchema approve(@PathVariable String id) {
        return schemaRegistryService.require(id);
    }

    @PostMapping("/{id}/activate")
    RegisteredSchema activate(@PathVariable String id) {
        return schemaRegistryService.activate(id);
    }

    @PostMapping("/{id}/deactivate")
    RegisteredSchema deactivate(@PathVariable String id) {
        return schemaRegistryService.require(id);
    }
}
