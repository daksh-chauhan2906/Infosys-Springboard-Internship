# EventSphere Beginner Guide

This guide explains everything about the EventSphere project from the ground up, designed for someone learning Java and Spring Boot for the first time.

---

## Part 1: Core Spring Boot Concepts

### What is Spring Boot?

Spring Boot is a Java framework that makes it easy to build web applications. Instead of writing hundreds of lines of configuration, Spring Boot sets up everything automatically. You just write your business logic.

Think of it like this:
- Without Spring Boot: You configure everything manually (servers, databases, routing).
- With Spring Boot: You add one annotation and it works.

### What is a Controller?

A Controller is a Java class that handles browser requests.

When a user types `/events` in their browser:
1. Spring sees the request.
2. It finds the `EventController` class.
3. It calls the method mapped to `/events`.
4. That method fetches data and returns a page name.

Example from EventSphere:
```java
@Controller
@RequestMapping("/events")
public class EventController {

    @GetMapping
    public String listEvents(Model model) {
        model.addAttribute("events", eventService.findAll());
        return "events/list"; // returns the Thymeleaf template name
    }
}
```

### What is a Service?

A Service contains the business logic. It sits between the Controller and the Repository.

The Controller asks the Service: "Give me all events."
The Service applies rules (validation, calculations) and then asks the Repository for data.

Example from EventSphere:
```java
@Service
public class EventService {
    public Event save(Event event) {
        event.setStatus(EventStatus.PLANNING); // business rule
        return eventRepository.save(event);
    }
}
```

### What is a Repository?

A Repository talks directly to the database. Spring Data JPA creates it automatically from an interface.

You just write method names, and Spring figures out the SQL:
```java
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByDateAsc(); // Spring creates the SQL automatically
}
```

### What is an Entity?

An Entity is a Java class that maps to a database table.

```java
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDate date;
}
```

This creates a table called `events` with columns `id`, `name`, `date`.

### What is JPA?

JPA (Java Persistence API) is a standard for mapping Java objects to database tables. Hibernate is the most popular JPA implementation. Spring Boot uses Hibernate automatically.

With JPA you never write SQL for basic operations. JPA translates Java method calls to SQL queries.

### What is Thymeleaf?

Thymeleaf is a Java templating engine. It lets you write HTML pages that display dynamic data from your Controller.

Example from EventSphere's event list page:
```html
<tr th:each="event : ${events}">
    <td th:text="${event.name}">Event Name</td>
    <td th:text="${event.date}">Date</td>
</tr>
```

`th:each` is like a for-each loop in HTML. `${events}` is the list the Controller put in the model.

### What is MySQL?

MySQL is a relational database. Data is stored in tables with rows and columns, just like a spreadsheet. EventSphere uses a database called `eventsphere` with tables like `events`, `attendees`, `vendors`, etc.

---

## Part 2: How a Browser Request Works in EventSphere

Here is the complete journey when a user visits `/events`:

```
Browser → Spring DispatcherServlet → EventController.listEvents()
       → EventService.findAll()
       → EventRepository.findAllByOrderByDateAsc()
       → MySQL Database (SELECT * FROM events ORDER BY date ASC)
       → Returns List<Event> to Repository
       → Repository returns to Service
       → Service returns to Controller
       → Controller adds to Model: model.addAttribute("events", events)
       → Thymeleaf renders events/list.html with the data
       → HTML page sent back to Browser
```

---

## Part 3: EventSphere Functionality Explained

### Event Management
Events are the core of the system. Each event has a name, date, time, description, status, and optional venue. The `Event` entity maps to the `events` table.

Creating an event: Browser fills the form → POST to `/events` → `EventController.createEvent()` → `EventService.save()` → status forced to PLANNING → saved to database.

### Venue Assignment
A venue (like "Main Auditorium") can be assigned to an event. Before assigning, `EventService.assignVenue()` checks for conflicts: is this venue already booked for the same date and time? If yes, it throws an exception.

### Resource Allocation
Resources like chairs, projectors, microphones are tracked with `totalQuantity` and `availableQuantity`. When you allocate 10 chairs to an event, `availableQuantity` decreases by 10. Deallocating restores it.

### Attendee Registration
When you register an attendee:
1. Check for duplicate email in the same event.
2. Generate `REG1001` (Registration ID) using the count of existing attendees.
3. Generate `TKT1001` (Ticket ID) the same way.
4. Set status to `REGISTERED`.
5. Fire a notification.

### Ticket Generation
Tickets are generated automatically during registration. The ticket page (`/attendees/{id}/ticket`) displays the Ticket ID, Registration ID, attendee name, event name, date, time, and venue.

### Attendance
Go to `/attendance` → select event → enter Ticket ID → the system finds the attendee, verifies the ticket belongs to this event, checks they are not already checked in, then sets status to `CHECKED_IN`.

### Vendor Management
Vendors (like catering companies) are added independently. They can then be assigned to specific events. The system prevents assigning the same vendor twice to the same event.

### Budget
Each event can have one budget (set via `/budget/event/{id}`). `BudgetService` calculates:
- Remaining Budget = Total Budget - Total Expenses
- Utilization % = (Total Expenses / Total Budget) × 100

### Expenses
Expenses are recorded per event with a category (VENUE, CATERING, etc.), description, amount, and date. The total is summed using a JPQL query with `COALESCE(SUM(...), 0)`.

### Sponsors
Sponsors are companies that fund events. You add a sponsor first, then record a sponsorship (amount + date) for a specific event. The system sums all sponsorship amounts per event.

### Approvals
Approval requests are created for events (e.g., "Budget Increase", "Venue Change"). They start as `PENDING`. An admin can approve or reject them. Each action creates a notification.

### Notifications
Notifications are stored in the `notifications` table. They are created automatically when:
- An attendee registers.
- A vendor is assigned.
- An approval is created/approved/rejected.
- Daily at 8 AM, if any event is scheduled for tomorrow.

### Dashboard
The dashboard fetches real counts from the database using repository methods like `attendeeRepository.count()`, `budgetRepository.sumAllBudgets()`, etc. Nothing is hard-coded.

### Analytics
The analytics page shows attendance rate, budget utilization, resource utilization, and a simple forecast (average registrations per event). Three Chart.js charts show:
1. Registrations per Event (bar chart)
2. Checked-In vs Not Checked-In (doughnut chart)
3. Budget vs Expenses (bar chart)

### Reports
The Event Report page shows all events with full details. You can export to CSV (three separate files: events, attendees, financial). PDF is done via a print-friendly HTML page — click "Print / Save as PDF" and use the browser's print dialog to save as PDF.

---

## Part 4: How REST APIs Work

A REST API is a way for other programs (not just browsers) to talk to EventSphere.

Instead of returning HTML pages, REST endpoints return JSON data.

Example:
```
GET /api/events
```
Returns:
```json
[
  { "id": 1, "name": "AI Workshop", "date": "2026-03-15", "status": "PLANNING" },
  { "id": 2, "name": "Python Bootcamp", "date": "2026-04-20", "status": "CONFIRMED" }
]
```

You can test REST APIs using Postman:
1. Open Postman.
2. Set method to GET.
3. Enter URL: http://localhost:8080/api/events
4. Add Basic Auth: username=admin, password=admin123
5. Click Send.

The `@RestController` annotation tells Spring to return JSON instead of a template name.

---

## Part 5: How Each Milestone Maps to the Application

| Milestone | What was built |
|---|---|
| Step 1 — Foundation | Event, Venue, Resource entities, services, controllers, templates |
| Step 2 — Attendees & Vendors | Attendee registration, ticket generation, check-in, vendor management |
| Step 3 — Finance & Approvals | Budget, expenses, sponsorships, approval workflow, notifications, REST APIs |
| Step 4 — Dashboard & Analytics | Enhanced dashboard with DB values, analytics page, Chart.js charts |
| Step 4 — Reports | Event report, CSV export, PDF print page |
| Step 4 — Security | Spring Security form login, in-memory users (admin/organizer) |
| Step 4 — Testing | JUnit 5 tests for all major business logic |
