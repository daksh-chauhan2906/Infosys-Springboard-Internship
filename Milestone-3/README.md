# EventSphere Event Management System

EventSphere is a Spring Boot web application for managing events, venues, and resources. It allows you to create and schedule events, assign venues, allocate physical resources, and track event lifecycle status — all through a server-side rendered UI built with Thymeleaf and Bootstrap.

---

## Prerequisites

- Java 17
- Maven 3.6+
- MySQL 8.x

---

## Database Setup

Before running the application, create the `eventsphere` schema in MySQL:

```sql
CREATE DATABASE eventsphere;
```

The application manages its own tables via `spring.jpa.hibernate.ddl-auto=update`, so no further SQL setup is required.

---

## Configuration

Open `src/main/resources/application.properties` and set the following three required properties to match your local MySQL installation:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/eventsphere
spring.datasource.username=root
spring.datasource.password=yourpassword
```

| Property | Description | Example value |
|---|---|---|
| `spring.datasource.url` | JDBC connection URL pointing to the `eventsphere` schema | `jdbc:mysql://localhost:3306/eventsphere` |
| `spring.datasource.username` | MySQL username | `root` |
| `spring.datasource.password` | MySQL password for the above user | `yourpassword` |

---

## Running the Application

```bash
$env:JAVA_HOME="C:\Users\Mi\.jdks\ms-17.0.17"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
mvn -version
Get-Service MySQL80
mvn spring-boot:run
```

Once started, open your browser and navigate to `http://localhost:8080`.

On first run the application automatically seeds sample venues, resources, and events so you can explore all features immediately.

---

## Project Structure

```
com.eventsphere
├── config        # DataInitializer and application configuration
├── controller    # Spring MVC controllers (HTTP request handling)
├── exception     # GlobalExceptionHandler and custom exception classes
├── model         # JPA entities and EventStatus enum
├── repository    # Spring Data JPA repository interfaces
└── service       # Business logic layer
```
