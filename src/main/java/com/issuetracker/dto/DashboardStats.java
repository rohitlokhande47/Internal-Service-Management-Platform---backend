package com.issuetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStats {

    private Long totalIssues;
    private Long openIssues;
    private Long inProgressIssues;
    private Long closedIssues;
    private Long myAssignedIssues;
}
