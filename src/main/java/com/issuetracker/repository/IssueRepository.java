package com.issuetracker.repository;

import com.issuetracker.model.Issue;
import com.issuetracker.model.IssueStatus;
import com.issuetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByAssignedTo(User user);

    List<Issue> findByStatus(IssueStatus status);

    List<Issue> findByCreatedBy(User user);

    long countByStatus(IssueStatus status);

    long countByAssignedTo(User user);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.status = :status")
    long countIssuesByStatus(@Param("status") IssueStatus status);
}
