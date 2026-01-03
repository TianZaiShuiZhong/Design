# Blog Backend

This is the Spring Boot backend for the personal blog website.

## Prerequisites

1.  **Java 17** or higher.
2.  **MySQL** Database.

## Setup

1.  Create a MySQL database named `blog_db`.
2.  Update `src/main/resources/application.properties` with your MySQL username and password if they are different from `root` / `password`.

```properties
spring.datasource.username=root
spring.datasource.password=password
```

## Running the Application

You can run the application using Maven:

```bash
./mvnw spring-boot:run
```

Or by running the `BlogApplication` class in your IDE.

## API Endpoints

### Auth
-   `POST /api/auth/register`: Register a new user.
-   `POST /api/auth/login`: Login.

### Blog
-   `GET /api/blog`: Get all posts.
-   `GET /api/blog/{id}`: Get post by ID.
-   `POST /api/blog`: Create a post.
-   `PUT /api/blog/{id}`: Update a post.
-   `DELETE /api/blog/{id}`: Delete a post.

### Photos
-   `GET /api/photos`: Get all photos.
-   `POST /api/photos`: Add a photo.

### Toolbox (File Sharing)
-   `POST /api/toolbox/upload`: Upload a file (returns a 6-digit code).
    -   Params: `file`, `hours` (default 24), `limit` (default -1).
-   `GET /api/toolbox/download/{code}`: Download a file using the code.
-   `GET /api/toolbox/info/{code}`: Get file info.

## Notes

-   The application will automatically create the necessary database tables on startup (`spring.jpa.hibernate.ddl-auto=update`).
-   Files uploaded via the Toolbox are stored in the `uploads` directory in the project root.
