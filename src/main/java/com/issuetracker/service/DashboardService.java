package com.issuetracker.service;

import com.issuetracker.dto.DashboardStats;
import com.issuetracker.exception.ResourceNotFoundException;
import com.issuetracker.model.IssueStatus;
import com.issuetracker.model.User;
import com.issuetracker.repository.IssueRepository;
import com.issuetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public DashboardStats getDashboardStats() {
        User currentUser = getCurrentUser();

        long totalIssues = issueRepository.count();
        long openIssues = issueRepository.countByStatus(IssueStatus.OPEN);
        long inProgressIssues = issueRepository.countByStatus(IssueStatus.IN_PROGRESS);
        long closedIssues = issueRepository.countByStatus(IssueStatus.CLOSED);
        long myAssignedIssues = issueRepository.countByAssignedTo(currentUser);

        return DashboardStats.builder()
                .totalIssues(totalIssues)
                .openIssues(openIssues)
                .inProgressIssues(inProgressIssues)
                .closedIssues(closedIssues)
                .myAssignedIssues(myAssignedIssues)
                .build();
    }
}
