package com.issuetracker.service;

import com.issuetracker.dto.IssueRequest;
import com.issuetracker.dto.IssueResponse;
import com.issuetracker.exception.ResourceNotFoundException;
import com.issuetracker.exception.UnauthorizedException;
import com.issuetracker.model.Issue;
import com.issuetracker.model.IssueStatus;
import com.issuetracker.model.Role;
import com.issuetracker.model.User;
import com.issuetracker.repository.IssueRepository;
import com.issuetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IssueService {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public IssueResponse createIssue(IssueRequest issueRequest) {
        User currentUser = getCurrentUser();

        User assignedTo = null;
        if (issueRequest.getAssignedToUserId() != null) {
            assignedTo = userRepository.findById(issueRequest.getAssignedToUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
        }

        Issue issue = Issue.builder()
                .title(issueRequest.getTitle())
                .description(issueRequest.getDescription())
                .priority(issueRequest.getPriority())
                .status(IssueStatus.OPEN)
                .createdBy(currentUser)
                .assignedTo(assignedTo)
                .build();

        Issue savedIssue = issueRepository.save(issue);
        return mapToResponse(savedIssue);
    }

    public List<IssueResponse> getAllIssues() {
        return issueRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public IssueResponse getIssueById(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));
        return mapToResponse(issue);
    }

    public IssueResponse updateIssue(Long id, IssueRequest issueRequest) {
        User currentUser = getCurrentUser();
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));

        // Only creator or admin can update
        if (!issue.getCreatedBy().getId().equals(currentUser.getId()) && !currentUser.getRole().equals(Role.ADMIN)) {
            throw new UnauthorizedException("Only creator or admin can update this issue");
        }

        issue.setTitle(issueRequest.getTitle());
        issue.setDescription(issueRequest.getDescription());
        issue.setPriority(issueRequest.getPriority());

        if (issueRequest.getAssignedToUserId() != null) {
            User assignedTo = userRepository.findById(issueRequest.getAssignedToUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            issue.setAssignedTo(assignedTo);
        } else {
            issue.setAssignedTo(null);
        }

        Issue updatedIssue = issueRepository.save(issue);
        return mapToResponse(updatedIssue);
    }

    public IssueResponse updateStatus(Long id, IssueStatus newStatus) {
        User currentUser = getCurrentUser();
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));

        // Only assignee or admin can change status
        if (issue.getAssignedTo() == null) {
            throw new UnauthorizedException("Issue must be assigned to someone to change status");
        }

        if (!issue.getAssignedTo().getId().equals(currentUser.getId()) && !currentUser.getRole().equals(Role.ADMIN)) {
            throw new UnauthorizedException("Only assignee or admin can change status");
        }

        issue.setStatus(newStatus);
        Issue updatedIssue = issueRepository.save(issue);
        return mapToResponse(updatedIssue);
    }

    public void deleteIssue(Long id) {
        User currentUser = getCurrentUser();

        if (!currentUser.getRole().equals(Role.ADMIN)) {
            throw new UnauthorizedException("Only admin can delete issues");
        }

        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));

        issueRepository.delete(issue);
    }

    private IssueResponse mapToResponse(Issue issue) {
        return IssueResponse.builder()
                .id(issue.getId())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .status(issue.getStatus())
                .priority(issue.getPriority())
                .createdBy(issue.getCreatedBy().getUsername())
                .assignedTo(issue.getAssignedTo() != null ? issue.getAssignedTo().getUsername() : null)
                .createdAt(issue.getCreatedAt())
                .updatedAt(issue.getUpdatedAt())
                .build();
    }
}
