# Admin Panel Backend

A Spring Boot backend application for an admin panel built with Clean Architecture principles.

## Architecture

This application follows Clean Architecture with the following layers:

- **Domain Layer**: Contains business entities and repository interfaces
- **Application Layer**: Contains use cases and application logic
- **Infrastructure Layer**: Contains external adapters (database, web controllers, security)

## Technology Stack

- Java 17
- Spring Boot 3.1.5
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- Maven

## Database Configuration

The application is configured to connect to PostgreSQL with:
- **Database**: Management
- **Username**: postgres
- **Password**: SRI#1212
- **URL**: jdbc:postgresql://localhost:5432/Management

## Setup Instructions

### Prerequisites

1. Java 17 or higher
2. Maven 3.6+
3. PostgreSQL 12+ with database named "Management"

### Database Setup

1. Install PostgreSQL
2. Create a database named "Management":
   ```sql
   CREATE DATABASE "Management";
   ```
3. Ensure PostgreSQL is running on localhost:5432

### Running the Application

1. Clone/download the project
2. Navigate to the project directory:
   ```bash
   cd admin-backend
   ```
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on port 8080 with context path `/api`.

## API Documentation

The application includes **Swagger/OpenAPI 3** documentation for all endpoints:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### Accessing Swagger UI

1. Start the application
2. Open your browser and navigate to: http://localhost:8080/swagger-ui.html
3. Use the "Authorize" button to add your JWT token for testing protected endpoints
4. Token format: `Bearer <your-jwt-token>`

### API Documentation Features

- **Interactive API testing** directly from the browser
- **Request/response examples** for all endpoints
- **Authentication integration** with JWT tokens
- **Data models documentation** with validation rules
- **Organized by tags**: Authentication, User Management, Dashboard

## Default Credentials

On first startup, the application creates a default admin user:

- **Username**: admin
- **Password**: admin123
- **Email**: admin@management.com

## API Endpoints

### Authentication

- `POST /api/auth/login` - Login with username/password

### User Management

- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user (Admin only)
- `PUT /api/users/{id}/enable` - Enable user (Admin only)
- `PUT /api/users/{id}/disable` - Disable user (Admin only)
- `GET /api/users/stats` - Get user statistics (Admin only)

### Dashboard

- `GET /api/dashboard/stats` - Get dashboard statistics
- `GET /api/dashboard/health` - Get application health status

## Security

The application uses JWT-based authentication. Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## Roles and Permissions

### Roles

- **ADMIN**: Full access to all resources
- **USER**: Limited access to read operations

### Permissions

- USER_READ: Read user information
- USER_WRITE: Create/update users
- USER_DELETE: Delete users
- ROLE_READ: Read role information
- ROLE_WRITE: Create/update roles
- DASHBOARD_READ: Access dashboard

## Clean Architecture Structure

```
src/main/java/com/management/admin/
├── domain/
│   ├── entities/           # Business entities
│   └── repositories/       # Repository interfaces
├── application/
│   ├── usecases/          # Business use cases
│   └── ports/             # Interface definitions
└── infrastructure/
    ├── adapters/
    │   ├── persistence/   # Database adapters
    │   └── web/          # REST controllers and DTOs
    └── config/           # Configuration classes
```

## Example API Usage

### Using Swagger UI (Recommended)

1. Navigate to http://localhost:8080/swagger-ui.html
2. Click "Authorize" and enter: `Bearer <your-jwt-token>`
3. Test any endpoint directly from the browser

### Using cURL

#### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### Create User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "username": "newuser",
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "roleName": "USER"
  }'
```

### Get Dashboard Stats

```bash
curl -X GET http://localhost:8080/api/dashboard/stats \
  -H "Authorization: Bearer <your-jwt-token>"
```

## Configuration

Key configuration properties in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/Management
spring.datasource.username=postgres
spring.datasource.password=SRI#1212

# JWT
app.jwt.secret=mySecretKey12345678901234567890123456789012345678901234567890
app.jwt.expiration=86400000

# Server
server.port=8080
server.servlet.context-path=/api
```

## Development

The application includes:

- Automatic database schema creation/updates
- Data initialization for default roles and admin user
- CORS configuration for frontend integration
- Comprehensive error handling
- JWT-based stateless authentication
- Role-based access control