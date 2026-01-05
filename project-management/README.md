# Project Management System - Refactored

This project is a **Project and Task Management System** refactored to adhere to strict **Hexagonal Architecture (Clean Architecture)** principles. It provides a RESTful API with JWT authentication and a simple Vanilla JS frontend.

## 🛠 Technologies Used
- **Language**: Java 17
- **Framework**: Spring Boot 3.4.1
- **Architecture**: Hexagonal (Ports & Adapters)
- **Database**: MySQL 8.0
- **Security**: Spring Security + JWT (JSON Web Tokens)
- **Documentation**: Swagger / OpenAPI 3
- **Testing**: JUnit 5 + Mockito
- **Containerization**: Docker & Docker Compose
- **Frontend**: HTML5, CSS3, Vanilla JavaScript

## 🏗 Technical Decisions & Architecture
1.  **Strict Hexagonal Architecture**:
    - **Domain Layer**: The core of the application. It contains the data models (`User`, `Project`, `Task`) and Port definitions (Interfaces). It has **zero dependencies** on frameworks like Spring or Hibernate. Objects use `UUID`s for unique identification.
    - **Application Layer**: Contains the implementation of Use Cases (e.g., `ActivateProjectService`). It implements Input Ports and uses Output Ports. This layer strictly enforces business rules (e.g., "A project can only be activated if it has at least one active task").
    - **Infrastructure Layer**: Contains Adapters that interact with external tools (Web Controllers, JpaRepositories, JWT Security, Audit Logging). Dependencies flow strictly **inward** toward the Domain.

2.  **Security**:
    - A custom `JwtTokenProvider` validates tokens.
    - Endpoints require a valid Bearer token (except login/register).
    - Access control is enforced at the Application level (only owners can modify their projects).

3.  **Ports & Adapters**:
    - Communication between layers happens strictly through Interfaces (Ports).
    - Input Ports define "what the system can do" (Use Cases).
    - Output Ports define "what the system needs" (Persistence, Audit, Notification).

## 🚀 How to Run the Application

### Prerequisites
- Docker & Docker Compose

### Steps
1.  Navigate to the project directory:
    ```bash
    cd project-management
    ```

2.  Build and start the application using Docker Compose:
    ```bash
    docker compose up --build
    ```
    *Note: The build process utilizes a Maven Docker image, so local Java installation is not strictly required.*

3.  Access the application:
    - **Frontend**: [http://localhost:8080](http://localhost:8080)
    - **Swagger API Docs**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 🧪 Test Credentials
The user database is initially empty. You can register a new user through the UI or API.

**Example Flow:**
1.  Go to `http://localhost:8080`.
2.  Click **Register**.
3.  Enter:
    - **Username**: `admin`
    - **Email**: `admin@example.com`
    - **Password**: `password123`
4.  Login with these credentials to access the dashboard.

## ✅ Running Tests
To execute the mandatory unit tests (which verify business rules without loading the Spring context):

```bash
docker compose run app mvn test
```
*Or if you have Maven installed locally:*
```bash
mvn test
```

## 📡 API Endpoints

### Authentication
- **POST** `/api/auth/register` - Register a new user
  ```json
  {
    "username": "john",
    "email": "john@example.com",
    "password": "password123"
  }
  ```
- **POST** `/api/auth/login` - Login and receive JWT token
  ```json
  {
    "username": "john",
    "password": "password123"
  }
  ```
  Response: `{ "token": "jwt-token-here" }`

### Projects (Require Authentication)
- **POST** `/api/projects` - Create a new project
  ```json
  {
    "name": "My New Project"
  }
  ```
- **GET** `/api/projects` - Get all projects for the current user
- **PATCH** `/api/projects/{id}/activate` - Activate a project (requires at least one active task)

### Tasks (Require Authentication)
- **POST** `/api/projects/{projectId}/tasks` - Create a task in a project
  ```json
  {
    "title": "Implement feature X"
  }
  ```
- **GET** `/api/projects/{projectId}/tasks` - Get all tasks for a project
- **PATCH** `/api/tasks/{id}/complete` - Mark a task as completed

**Note**: All authenticated endpoints require a `Authorization: Bearer {token}` header.

## 📋 Business Rules
1. **Project Creation**: Projects are created in `DRAFT` status by default.
2. **Project Activation**: A project can only be activated if it has at least one active (non-deleted) task.
3. **Access Control**: Only the project owner can manage (activate, add tasks, complete tasks) their projects.
4. **Task Completion**: Tasks can only be marked as completed by the project owner.

## 📚 Additional Information
- **Swagger Documentation**: Available at `http://localhost:8080/swagger-ui.html` when the application is running.
- **Database**: MySQL 8.0 running on port 3307 (host) and 3306 (container).
- **Application Port**: 8080
