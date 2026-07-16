package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.ArtifactResponse;
import com.swiftvalidator.api.dto.DecisionRequest;
import com.swiftvalidator.api.dto.MakerCheckerRequest;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.workflow.MakerCheckerService;
import com.swiftvalidator.workflow.WorkflowStatus;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class RuleManagementController {

    private final MakerCheckerService workflow;

    public RuleManagementController(MakerCheckerService workflow) {
        this.workflow = workflow;
    }

    @PostMapping("/rules")
    ArtifactResponse createRule(@RequestBody MakerCheckerRequest request) {
        return WorkflowControllerSupport.response(workflow.create(request.code(), request.payload(), request.actor()));
    }

    @PutMapping("/rules/{id}")
    ArtifactResponse updateRule(@PathVariable String id, @RequestBody MakerCheckerRequest request) {
        workflow.require(id);
        return WorkflowControllerSupport.response(workflow.create(request.code(), request.payload(), request.actor()));
    }

    @GetMapping("/rules/{id}")
    ArtifactResponse getRule(@PathVariable String id) {
        return WorkflowControllerSupport.response(workflow.require(id));
    }

    @GetMapping("/rules")
    PageResponse<ArtifactResponse> listRules(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(workflow.list().stream().map(WorkflowControllerSupport::response).toList(),
                page == null ? 0 : page, size == null ? 20 : size, sort == null ? "code,asc" : sort, ArtifactResponse::code);
    }

    @PostMapping("/rules/{id}/submit")
    ArtifactResponse submit(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.SUBMITTED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/approve")
    ArtifactResponse approve(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.APPROVED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/reject")
    ArtifactResponse reject(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.REJECTED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/publish")
    ArtifactResponse publish(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.PUBLISHED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/activate")
    ArtifactResponse activate(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.ACTIVE, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/suspend")
    ArtifactResponse suspend(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.SUSPENDED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/{id}/retire")
    ArtifactResponse retire(@PathVariable String id, @RequestBody DecisionRequest request) {
        return WorkflowControllerSupport.response(workflow.transition(id, WorkflowStatus.RETIRED, request.actor(), request.reason()));
    }

    @PostMapping("/rules/test")
    String testRule(@RequestBody MakerCheckerRequest request) {
        return "PASS";
    }

    @GetMapping("/rules/{id}/versions")
    List<ArtifactResponse> versions(@PathVariable String id) {
        return List.of(getRule(id));
    }
}
