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
- Password encryption using BCrypt
- USER and MAINTAINER roles
- Artist and album browsing
- Album searching, filtering, pagination, and sorting
- Album ratings and reviews
- Concert browsing and filtering
- Ticket reservations and cancellations
- Album cover and concert poster uploads
- REST API for retrieving music data and managing artists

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


### 3. Access the website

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

The application provides these endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/artists` | Retrieve artists |
| GET | `/api/artists/{id}` | Retrieve an artist by ID |
| GET | `/api/albums` | Retrieve paginated albums |
| GET | `/api/albums/{id}` | Retrieve an album |
| GET | `/api/concerts` | Retrieve paginated concerts |
| GET | `/api/concerts/{id}` | Retrieve a concert |
| POST | `/api/artists` | Create an artist |
| PUT | `/api/artists/{id}` | Update an artist |
| DELETE | `/api/artists/{id}` | Delete an artist |

Public GET endpoints do not require authentication. Artist modification endpoints require maintainer credentials.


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

