# EventSphere - Event Management System

EventSphere is a full-featured event management web application built with Java 17 and Spring Boot. It allows organizations to manage events, venues, resources, attendees, vendors, budgets, expenses, sponsorships, approvals, and notifications — all through a clean web interface.

---

## Features

- **Event Management** — Create, edit, delete events. Assign venues. Track status (Planning, Confirmed, Completed, Cancelled).
- **Venue Management** — Add venues with name, location, capacity. Conflict detection prevents double-booking.
- **Resource Management** — Track resources (chairs, projectors, etc.) with allocation and availability.
- **Attendee Registration** — Register attendees per event. Auto-generates Registration ID (REG1001) and Ticket ID (TKT1001). Duplicate email prevention.
- **Attendance Check-In** — Mark attendees as checked-in using Ticket ID.
- **Vendor Management** — Add vendors, assign them to events. Duplicate assignment prevention.
- **Budget & Expenses** — Set event budgets in BigDecimal. Add expenses by category. Auto-calculates remaining budget and utilization %.
- **Sponsorship Management** — Add sponsors and record sponsorship amounts per event.
- **Approval Requests** — Create approval requests for events. Approve or reject with notifications.
- **Notifications** — In-app notifications for registration, vendor assignment, approvals, and daily reminders.
- **Dashboard** — Real-time stats: events, attendees, checked-in, vendors, venues, resources, budget, expenses, sponsorship.
- **Analytics** — Attendance rate, budget utilization, resource utilization, attendance forecast charts (Chart.js).
- **Reports** — Event report with all details. CSV export for events, attendees, and financials. PDF via browser print.
- **REST APIs** — CRUD endpoints for events, attendees, vendors, resources, and budget.
- **Spring Security** — Form login with ADMIN and ORGANIZER roles.

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8.x |
| Templating | Thymeleaf |
| CSS/JS | Bootstrap 5.3.2 (WebJar) |
| Charts | Chart.js 4.4.2 (CDN) |
| Security | Spring Security 6 |
| Build | Maven |
| Testing | JUnit 5 + Mockito |

---

## Requirements

- Java 17+
- Maven 3.6+
- MySQL 8.x

---

## Installation

### 1. Create the MySQL Database

```sql
CREATE DATABASE eventsphere;
```

### 2. Configure application.properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/eventsphere?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Run the Application

```bash
$env:JAVA_HOME="C:\Users\Mi\.jdks\ms-17.0.17"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
mvn -version
mvn spring-boot:run
```

Open: http://localhost:8080

---

## Login Credentials

| Username | Password | Role |
|---|---|---|
| admin | admin123 | ADMIN |
| organizer | organizer123 | ORGANIZER |

---

## Application URLs

| URL | Purpose |
|---|---|
| / | Dashboard |
| /events | Event list |
| /venues | Venue list |
| /resources | Resource list |
| /attendees | Attendee list |
| /attendees/register | Register attendee |
| /attendance | Attendance check-in |
| /vendors | Vendor list |
| /sponsors | Sponsor list |
| /approvals | Approval requests |
| /notifications | Notifications |
| /analytics | Analytics + Charts |
| /reports/events | Event report |
| /reports/csv/events | CSV export (events) |
| /reports/csv/attendees | CSV export (attendees) |
| /reports/csv/financial | CSV export (financial) |
| /reports/events/{id}/pdf | PDF report (browser print) |
| /login | Login page |
| /logout | Logout |

---

## REST API Endpoints

| Method | URL | Description |
|---|---|---|
| GET | /api/events | List all events |
| GET | /api/events/{id} | Get event by ID |
| POST | /api/events | Create event |
| PUT | /api/events/{id} | Update event |
| DELETE | /api/events/{id} | Delete event |
| GET | /api/attendees | List all attendees |
| GET | /api/attendees/{id} | Get attendee |
| POST | /api/attendees | Register attendee |
| DELETE | /api/attendees/{id} | Delete attendee |
| GET | /api/vendors | List all vendors |
| GET | /api/vendors/{id} | Get vendor |
| POST | /api/vendors | Create vendor |
| PUT | /api/vendors/{id} | Update vendor |
| DELETE | /api/vendors/{id} | Delete vendor |
| GET | /api/resources | List resources |
| GET | /api/resources/{id} | Get resource |
| POST | /api/resources | Create resource |
| PUT | /api/resources/{id} | Update resource |
| DELETE | /api/resources/{id} | Delete resource |
| GET | /api/budgets/{eventId} | Get budget + expenses |

---

## Project Architecture

```
src/main/java/com/eventsphere/
├── api/            # REST API controllers (@RestController)
├── config/         # SecurityConfig, DataInitializer, ScheduledTasks
├── controller/     # MVC controllers (@Controller)
├── exception/      # ResourceNotFoundException, GlobalExceptionHandler
├── model/          # JPA entities and enums
├── repository/     # Spring Data JPA interfaces
└── service/        # Business logic layer
```

---

## Database Relationships

- **Event** has one **Budget** (OneToOne)
- **Event** has many **Attendees** (OneToMany)
- **Event** has many **Expenses** (OneToMany)
- **Event** has many **ResourceAllocations** (OneToMany, cascades)
- **Event** has many **VendorAssignments** (ManyToMany via join table)
- **Event** has many **Sponsorships** (OneToMany)
- **Event** has many **ApprovalRequests** (OneToMany)
- **ResourceAllocation** links **Event** and **Resource** (ManyToOne each)
- **VendorAssignment** links **Event** and **Vendor** (ManyToOne each)
- **Sponsorship** links **Event** and **Sponsor** (ManyToOne each)

---

## Testing

```bash
mvn test
```

Tests cover: event creation, venue conflict, resource over-allocation, attendee registration, duplicate registration, check-in, duplicate check-in, vendor assignment, duplicate vendor assignment, budget calculation.

---

## Future Improvements

- Email notifications (Spring Mail)
- Role-based page access (ADMIN vs ORGANIZER separation)
- Event capacity tracking (Venue capacity vs registrations)
- Export to Excel
- Attendee self-registration portal
- Payment integration for ticket purchase
