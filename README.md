# Issue Tracker API

A Spring Boot REST API for managing issues and tracking project workflow. Built with Java 17, Spring Security, JWT authentication, and MySQL database.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT (JJWT)
- **Spring Data JPA** with Hibernate
- **MySQL 8.0**
- **Lombok**
- **Maven**

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+
- Git

## Local Setup

### 1. Clone & Navigate
```bash
cd /path/to/project1
```

### 2. Create MySQL Database
```sql
CREATE DATABASE issue_tracker;
USE issue_tracker;
```

Update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build & Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

### 4. Sample Data
The application auto-initializes the database on first run with:
- **Admin User**: `admin` / `admin123`
- **Regular Users**: `john`, `jane`, `bob` (password: `username123`)
- **5 Sample Issues** across different statuses

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| **Authentication** |
| POST | `/auth/register` | ✗ | Register new user |
| POST | `/auth/login` | ✗ | Login & get JWT token |
| **Issues** |
| POST | `/issues` | ✓ | Create new issue |
| GET | `/issues` | ✓ | Get all issues |
| GET | `/issues/{id}` | ✓ | Get issue by ID |
| PUT | `/issues/{id}` | ✓ | Update issue (creator/admin only) |
| PATCH | `/issues/{id}/status?status=OPEN` | ✓ | Update issue status (assignee/admin only) |
| DELETE | `/issues/{id}` | ✓ | Delete issue (admin only) |
| **Comments** |
| POST | `/issues/{issueId}/comments` | ✓ | Add comment to issue |
| GET | `/issues/{issueId}/comments` | ✓ | Get issue comments |
| DELETE | `/issues/{issueId}/comments/{commentId}` | ✓ | Delete comment (author/admin only) |
| **Dashboard** |
| GET | `/dashboard/stats` | ✓ | Get dashboard statistics |

## Sample cURL Commands

### 1. Register New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "newuser@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "newuser",
  "role": "USER"
}
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "role": "ADMIN"
}
```

### 3. Create Issue (Requires Token)
```bash
curl -X POST http://localhost:8080/api/issues \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "Fix homepage layout",
    "description": "Homepage elements are misaligned on mobile",
    "priority": "MEDIUM",
    "assignedToUserId": 2
  }'
```

**Response:**
```json
{
  "id": 6,
  "title": "Fix homepage layout",
  "description": "Homepage elements are misaligned on mobile",
  "status": "OPEN",
  "priority": "MEDIUM",
  "createdBy": "admin",
  "assignedTo": "john",
  "createdAt": "2026-04-18T10:30:00",
  "updatedAt": "2026-04-18T10:30:00"
}
```

### 4. Get All Issues
```bash
curl -X GET http://localhost:8080/api/issues \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 5. Update Issue Status
```bash
curl -X PATCH "http://localhost:8080/api/issues/1/status?status=IN_PROGRESS" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 6. Add Comment to Issue
```bash
curl -X POST http://localhost:8080/api/issues/1/comments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "content": "I have started working on this issue"
  }'
```

### 7. Get Dashboard Stats
```bash
curl -X GET http://localhost:8080/api/dashboard/stats \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**Response:**
```json
{
  "totalIssues": 6,
  "openIssues": 2,
  "inProgressIssues": 2,
  "closedIssues": 1,
  "myAssignedIssues": 3
}
```

## Authorization

The API uses JWT (JSON Web Tokens) for authentication. Include the token in the `Authorization` header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

## Error Handling

The API returns standardized error responses:

### 400 Bad Request (Validation Error)
```json
{
  "status": 400,
  "message": "Validation failed",
  "fieldErrors": {
    "title": "Title is required",
    "priority": "Priority is required"
  },
  "timestamp": "2026-04-18T10:30:00",
  "path": "/api/issues"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "message": "Issue not found",
  "timestamp": "2026-04-18T10:30:00",
  "path": "/api/issues/999"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "message": "Only creator or admin can update this issue",
  "timestamp": "2026-04-18T10:30:00",
  "path": "/api/issues/1"
}
```

## Project Structure

```
src/main/java/com/issuetracker/
├── IssueTrackerApplication.java      # Main application class
├── DataInitializer.java              # Sample data initialization
├── controller/
│   ├── AuthController.java           # Authentication endpoints
│   ├── IssueController.java          # Issue management endpoints
│   ├── CommentController.java        # Comment endpoints
│   └── DashboardController.java      # Dashboard endpoints
├── service/
│   ├── AuthService.java              # Authentication logic
│   ├── IssueService.java             # Issue business logic
│   ├── CommentService.java           # Comment business logic
│   └── DashboardService.java         # Dashboard statistics
├── repository/
│   ├── UserRepository.java           # User database queries
│   ├── IssueRepository.java          # Issue database queries
│   └── CommentRepository.java        # Comment database queries
├── model/
│   ├── User.java                     # User entity
│   ├── Issue.java                    # Issue entity
│   ├── Comment.java                  # Comment entity
│   ├── Role.java                     # Role enum
│   ├── IssueStatus.java              # Issue status enum
│   └── Priority.java                 # Priority enum
├── dto/
│   ├── AuthResponse.java
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── IssueRequest.java
│   ├── IssueResponse.java
│   ├── CommentRequest.java
│   ├── CommentResponse.java
│   └── DashboardStats.java
├── security/
│   ├── JwtUtil.java                  # JWT token generation/validation
│   ├── JwtAuthFilter.java            # JWT authentication filter
│   └── UserDetailsServiceImpl.java    # User details service
├── config/
│   └── SecurityConfig.java           # Spring Security configuration
└── exception/
    ├── GlobalExceptionHandler.java   # Global exception handling
    ├── ResourceNotFoundException.java
    ├── UnauthorizedException.java
    ├── DuplicateResourceException.java
    └── ErrorResponse.java            # Error response DTO
```

## Features

✓ JWT-based authentication  
✓ Role-based access control (Admin/User)  
✓ Issue lifecycle management (OPEN → IN_PROGRESS → CLOSED)  
✓ Issue assignment to users  
✓ Priority levels (LOW/MEDIUM/HIGH)  
✓ Comments on issues  
✓ Dashboard with statistics  
✓ Input validation with Bean Validation  
✓ Global exception handling  
✓ Automatic timestamp management  
✓ Lazy loading for relationships  

## Security

- Passwords are hashed using BCrypt
- JWT tokens expire after 24 hours
- CSRF protection disabled for stateless API
- Authentication required for all endpoints except `/auth/**`
- Role-based authorization for sensitive operations

## Testing

Test the API endpoints using:
- **cURL** (see commands above)
- **Postman** - Import API collection
- **REST Client** extensions in VS Code

## Future Enhancements

- Pagination and sorting for list endpoints
- Issue search and filtering
- Email notifications
- Issue labels and milestones
- Activity audit log
- Rate limiting
- API documentation with Swagger/OpenAPI

## License

MIT License
# Internal-Service-Management-Platform---backend
