package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.ArtifactResponse;
import com.swiftvalidator.api.dto.DecisionRequest;
import com.swiftvalidator.api.dto.MakerCheckerRequest;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.workflow.MakerCheckerService;
import com.swiftvalidator.workflow.WorkflowStatus;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rule-sets")
public class RuleSetController {

    private final MakerCheckerService workflow;

    public RuleSetController(MakerCheckerService workflow) {
        this.workflow = workflow;
    }

    @PostMapping
    ArtifactResponse create(@RequestBody MakerCheckerRequest request) {
        return WorkflowControllerSupport.response(workflow.create(request.code(), request.payload(), request.actor()));
    }

    @PutMapping("/{id}")
    ArtifactResponse update(@PathVariable String id, @RequestBody MakerCheckerRequest request) {
        workflow.require(id);
        return WorkflowControllerSupport.response(workflow.create(request.code(), request.payload(), request.actor()));
    }

    @GetMapping("/{id}")
    ArtifactResponse get(@PathVariable String id) {
        return WorkflowControllerSupport.response(workflow.require(id));
    }

    @GetMapping
    PageResponse<ArtifactResponse> list(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(workflow.list().stream().map(WorkflowControllerSupport::response).toList(),
                page == null ? 0 : page, size == null ? 20 : size, sort == null ? "code,asc" : sort, ArtifactResponse::code);
    }

    @PostMapping("/{id}/rules")
    ArtifactResponse addRule(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.SUBMITTED, request.actor(), "rule added"));
    }

    @PostMapping("/{id}/publish")
    ArtifactResponse publish(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.PUBLISHED, request.actor(), request.reason()));
    }

    @PostMapping("/{id}/activate")
    ArtifactResponse activate(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.ACTIVE, request.actor(), request.reason()));
    }

    @PostMapping("/{id}/rollback")
    ArtifactResponse rollback(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.ACTIVE, request.actor(), "rollback: " + request.reason()));
    }
}
