package com.issuetracker;

import com.issuetracker.model.*;
import com.issuetracker.repository.IssueRepository;
import com.issuetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if database is empty
        if (userRepository.count() > 0) {
            return;
        }

        // Create admin user
        User admin = User.builder()
                .username("admin")
                .email("admin@issuetracker.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();
        User savedAdmin = userRepository.save(admin);

        // Create regular users
        User user1 = User.builder()
                .username("john")
                .email("john@issuetracker.com")
                .password(passwordEncoder.encode("john123"))
                .role(Role.USER)
                .build();
        User savedUser1 = userRepository.save(user1);

        User user2 = User.builder()
                .username("jane")
                .email("jane@issuetracker.com")
                .password(passwordEncoder.encode("jane123"))
                .role(Role.USER)
                .build();
        User savedUser2 = userRepository.save(user2);

        User user3 = User.builder()
                .username("bob")
                .email("bob@issuetracker.com")
                .password(passwordEncoder.encode("bob123"))
                .role(Role.USER)
                .build();
        User savedUser3 = userRepository.save(user3);

        // Create sample issues
        Issue issue1 = Issue.builder()
                .title("Login functionality broken")
                .description("Users unable to login with correct credentials")
                .status(IssueStatus.OPEN)
                .priority(Priority.HIGH)
                .createdBy(savedAdmin)
                .assignedTo(savedUser1)
                .build();
        issueRepository.save(issue1);

        Issue issue2 = Issue.builder()
                .title("Dashboard stats not updating")
                .description("Dashboard statistics are not reflecting latest changes")
                .status(IssueStatus.IN_PROGRESS)
                .priority(Priority.MEDIUM)
                .createdBy(savedUser1)
                .assignedTo(savedUser2)
                .build();
        issueRepository.save(issue2);

        Issue issue3 = Issue.builder()
                .title("Add export to CSV feature")
                .description("Users should be able to export issues to CSV format")
                .status(IssueStatus.OPEN)
                .priority(Priority.LOW)
                .createdBy(savedUser2)
                .assignedTo(null)
                .build();
        issueRepository.save(issue3);

        Issue issue4 = Issue.builder()
                .title("Fix typo in welcome message")
                .description("Welcome message contains typo: 'welcom' instead of 'welcome'")
                .status(IssueStatus.CLOSED)
                .priority(Priority.LOW)
                .createdBy(savedUser3)
                .assignedTo(savedUser1)
                .build();
        issueRepository.save(issue4);

        Issue issue5 = Issue.builder()
                .title("Implement two-factor authentication")
                .description("Add 2FA support for enhanced security")
                .status(IssueStatus.IN_PROGRESS)
                .priority(Priority.HIGH)
                .createdBy(savedAdmin)
                .assignedTo(savedUser3)
                .build();
        issueRepository.save(issue5);

        System.out.println("✓ Database initialized with sample data");
        System.out.println("✓ Admin user: admin / admin123");
        System.out.println("✓ Regular users: john/jane/bob with password123");
    }
}
