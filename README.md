# Blogging Platform API

Robust RESTful API built with **Java 21, Spring Boot, and PostgreSQL**, featuring JWT authentication, role-based authorization, post status management, user profiles, rate limiting, caching, and fully documented endpoints using Swagger (OpenAPI).

---

## Quick Start

### Prerequisites

- Java 21+
- PostgreSQL (or use the default H2 for testing)
- Maven (wrapper included)

### 1. Clone and configure

```bash
git clone https://github.com/lautarorisso/blogging-platform-api.git
cd blogging-platform-api
cp .env.example .env
# Edit .env with your database credentials
```

### 2. Run

```bash
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Language runtime |
| Spring Boot 3.5 | Framework |
| Spring Security | Authentication & authorization |
| Spring Data JPA | Data access layer |
| PostgreSQL | Production database |
| H2 | Test database |
| Spring Cache | ConcurrentHashMap caching |
| Spring Actuator | Health & monitoring |
| Spring OpenAPI | API documentation |
| JUnit 5 / Mockito | Testing |
| Lombok | Boilerplate reduction |
| Jakarta Validation | Request validation |

---

## Features

### Authentication & Authorization
- User registration and login with JWT tokens
- Role-based access control: `USER` and `ADMIN`
- Password change endpoint

### Post Management
- Create, read, update, delete blog posts
- Post statuses: `DRAFT`, `PUBLISHED`, `ARCHIVED`
- DRAFT/ARCHIVED posts visible only to the author and admins
- Filter posts by search term (title)
- Pagination support (max page size: 100)

### User Profiles
- View and update profile (bio)
- Delete own account
- JPA auditing with automatic timestamps

### Security & Performance
- Rate limiting: 10 req/min for auth endpoints, 100 req/min for the rest
- CORS limited to the configured origins (`CORS_ALLOWED_ORIGINS`)
- Spring caching on post and user lookups
- Request validation on all inputs

### Monitoring
- Spring Actuator health and info endpoints
- Structured logging with log rotation

---

## API Documentation

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

---

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_NAME` | Database name | blog_db |
| `DB_USER` | Database username | postgres |
| `DB_PASSWORD` | Database password | postgres |
| `JWT_SECRET` | JWT signing secret | (required) |
| `JWT_ISSUER` | JWT issuer claim | auth-service |
| `SERVER_PORT` | Server port | 8080 |
| `CORS_ALLOWED_ORIGINS` | Browser origins allowed to call the API, comma-separated | http://localhost:3000,http://localhost:5173 |

---

## Endpoints

### Auth (`/auth`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a new user |
| POST | `/auth/login` | Public | Login and get JWT token |

### Posts (`/posts`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/posts` | Public | List published posts (paginated, searchable) |
| GET | `/posts/{id}` | Public | Get a single post |
| POST | `/posts` | USER | Create a new post |
| PUT | `/posts/{id}` | Author/Admin | Update a post |
| DELETE | `/posts/{id}` | Author/Admin | Delete a post |

### User Profile (`/users/me`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/users/me` | USER/ADMIN | Get current user profile |
| PUT | `/users/me` | USER/ADMIN | Update bio |
| DELETE | `/users/me` | USER/ADMIN | Delete own account |
| POST | `/users/me/change-password` | USER/ADMIN | Change password |

### Monitoring (`/actuator`)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/actuator/health` | Public | Application health |
| GET | `/actuator/info` | Public | Application info |

---

## Testing

```bash
./mvnw test
```

30 tests covering services, filters, and integration tests.

---

## Project Structure

```
src/
├── main/java/com/lautarorisso/blogging_platform_api/
│   ├── BloggingPlatformApiApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── SwaggerConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── PostController.java
│   │   └── UserController.java
│   ├── dto/
│   │   ├── AuthResponse.java
│   │   ├── ChangePasswordRequest.java
│   │   ├── ErrorResponse.java
│   │   ├── LoginRequest.java
│   │   ├── PageResponse.java
│   │   ├── PostRequest.java
│   │   ├── PostResponse.java
│   │   ├── RegisterRequest.java
│   │   ├── ValidationErrorResponse.java
│   │   ├── UserProfileResponse.java
│   │   ├── UserResponse.java
│   │   └── UserUpdateRequest.java
│   ├── exception/
│   │   ├── ForbiddenException.java
│   │   ├── GlobalExceptionHandler.java
│   │   ├── InvalidCredentialsException.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── UsernameAlreadyExistsException.java
│   │   └── UserNotFoundException.java
│   ├── mapper/
│   │   ├── PageMapper.java
│   │   └── PostMapper.java
│   ├── model/
│   │   ├── PostEntity.java
│   │   ├── PostStatus.java
│   │   ├── TagEntity.java
│   │   └── UserEntity.java
│   ├── repository/
│   │   ├── PostRepository.java
│   │   ├── TagRepository.java
│   │   └── UserRepository.java
│   ├── security/
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── JwtService.java
│   │   ├── RateLimitingFilter.java
│   │   ├── Role.java
│   │   └── UserDetailsServiceImpl.java
│   └── service/
│       ├── AuthService.java
│       ├── PostService.java
│       └── UserService.java
└── test/
    ├── java/.../
    │   ├── BloggingPlatformApiApplicationTests.java
    │   ├── security/RateLimitingFilterTest.java
    │   └── service/
    │       ├── AuthServiceTest.java
    │       ├── PostServiceTest.java
    │       └── UserServiceTest.java
    └── resources/
        └── application-test.properties
```

---

## License

This project is open source.
