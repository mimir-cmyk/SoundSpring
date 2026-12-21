# SoundSpring

SoundSpring is a Java Spring Boot application for exploring music, reviewing albums, and reserving concert tickets. It includes a Thymeleaf-based website, a REST API, and PostgreSQL database integration.

## Technologies

- Java 21
- Spring Boot 4
- Spring MVC
- Spring Data JPA / Hibernate
- Spring Security
- Jakarta Bean Validation
- PostgreSQL
- Thymeleaf
- Bootstrap 5
- Maven

## Features

- User registration and login
- Password hashing using BCrypt
- USER and MAINTAINER roles
- Artist and album browsing
- Album searching, filtering, pagination, and sorting
- Album ratings and reviews
- Concert browsing and filtering
- Ticket reservations and cancellations
- Album cover and concert poster uploads
- REST API for catalogue CRUD, profiles, reviews and bookings

## Architecture

The application follows a layered architecture:

**Controller → Service → Repository → Entity → Database**

Main packages:

- `controller` — HTTP requests, REST API, and Thymeleaf pages
- `service` — business logic and transactions
- `repository` — Spring Data JPA database access
- `entity` — persistent data models and relationships
- `dto` — incoming request objects and validation
- `config` — security, initialization, and web configuration

Dependencies are wired using constructor injection.

## Database Model

SoundSpring uses eight entities:

- User
- Artist
- Album
- Song
- Genre
- Review
- Concert
- Booking

Relationships include `@OneToMany`, `@ManyToOne`, and `@ManyToMany`.

Spring Data JPA repositories provide derived query methods, custom `@Query` methods, pagination, and sorting.

Business operations that modify data use `@Transactional`.


## Running the application

1. Install Java 21 and PostgreSQL. Create a database named `soundspring`.
2. Set the following environment variables before starting the application (PowerShell example):

   ```powershell
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "your-postgresql-password"
   $env:SOUNDSPRING_MAINTAINER_PASSWORD = "your-maintainer-password"
   .\mvnw.cmd spring-boot:run
   ```

   Use your own passwords. The maintainer password is used only when the account is first created; changing the variable does not reset an existing account. The maintainer username is `maintainer`. Alternatively, set the same environment variables in the IntelliJ run configuration.

3. Open `http://localhost:8080/swagger-ui.html`. Public endpoints can be tested without signing in. Use **Authorize** to enter the credentials of an existing account. Register a USER account using `POST /api/auth/register` or the website. Catalogue writes require the MAINTAINER account.

### Access the website

| Page | URL |
|---|---|
| Homepage | `/` |
| Albums | `/albums` |
| Artists | `/artists` |
| Concerts | `/concerts` |
| Registration | `/register` |
| Login | `/login` |
| My Bookings | `/bookings` |
| Maintainer Uploads | `/maintenance` |

The maintenance page is restricted to users with the `MAINTAINER` role.

## REST API

The application provides these endpoints (JSON request and response bodies):

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/artists`, `/api/artists/{id}` | Public |
| GET | `/api/albums`, `/api/albums/{id}` | Public |
| GET | `/api/concerts`, `/api/concerts/{id}` | Public |
| GET | `/api/genres` | Public |
| POST | `/api/artists`, `/api/albums`, `/api/concerts` | MAINTAINER |
| PUT, DELETE | `/api/artists/{id}`, `/api/albums/{id}`, `/api/concerts/{id}` | MAINTAINER |
| POST | `/api/auth/register` | Public |
| GET, PUT | `/api/profile` | Authenticated |
| GET | `/api/reviews/albums/{albumId}` | Public |
| POST | `/api/reviews/albums/{albumId}` | Authenticated |
| GET, PUT, DELETE | `/api/reviews/{reviewId}` | Owner |
| GET | `/api/bookings`, `/api/bookings/{bookingId}` | Authenticated / owner |
| POST | `/api/bookings/concerts/{concertId}` | Authenticated |
| PUT | `/api/bookings/{bookingId}/cancel` | Owner |

The API uses stateless HTTP Basic authentication and does not use sessions or HTML login forms. CSRF protection is disabled for the API and remains enabled for the website. The API returns structured JSON errors, including 400 for invalid data, 401 for missing or invalid credentials, 403 for insufficient permissions, 404 for missing resources and 409 for business conflicts. Successful DELETE operations return 204 without a body.

Swagger UI: `/swagger-ui.html`
OpenAPI document: `/v3/api-docs`

Use HTTPS when deploying HTTP Basic authentication outside localhost.

## Validation

Incoming data is validated with Jakarta Bean Validation annotations, including:

- `@NotBlank`
- `@NotNull`
- `@Size`
- `@Email`
- `@Min`
- `@Max`
- `@Valid`

## File Uploads

The maintainer can upload album covers and concert posters.

Uploads use `MultipartFile` and HTML forms with `multipart/form-data`.

The application validates JPG and PNG images, stores them in the configured upload directory, and saves their paths in PostgreSQL.

## Pagination and Sorting

Spring Data `Pageable`, `PageRequest`, and `Sort` are used for server-side pagination and sorting of album and concert results.