package com.issuetracker.controller;

import com.issuetracker.dto.IssueRequest;
import com.issuetracker.dto.IssueResponse;
import com.issuetracker.model.IssueStatus;
import com.issuetracker.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/issues")
@PreAuthorize("isAuthenticated()")
public class IssueController {

    @Autowired
    private IssueService issueService;

    @PostMapping
    public ResponseEntity<IssueResponse> createIssue(@Valid @RequestBody IssueRequest issueRequest) {
        IssueResponse issueResponse = issueService.createIssue(issueRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(issueResponse);
    }

    @GetMapping
    public ResponseEntity<List<IssueResponse>> getAllIssues() {
        List<IssueResponse> issues = issueService.getAllIssues();
        return ResponseEntity.ok(issues);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssueById(@PathVariable Long id) {
        IssueResponse issueResponse = issueService.getIssueById(id);
        return ResponseEntity.ok(issueResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IssueResponse> updateIssue(@PathVariable Long id, @Valid @RequestBody IssueRequest issueRequest) {
        IssueResponse issueResponse = issueService.updateIssue(id, issueRequest);
        return ResponseEntity.ok(issueResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<IssueResponse> updateStatus(@PathVariable Long id, @RequestParam IssueStatus status) {
        IssueResponse issueResponse = issueService.updateStatus(id, status);
        return ResponseEntity.ok(issueResponse);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long id) {
        issueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }
}
