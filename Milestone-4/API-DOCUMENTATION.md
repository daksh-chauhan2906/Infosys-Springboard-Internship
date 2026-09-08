# EventSphere REST API Documentation

All REST API endpoints require authentication. Use HTTP Basic Auth with the credentials below, or log in via the web UI first.

**Base URL:** `http://localhost:8080`

**Authentication:** Basic Auth
- Username: `admin` / Password: `admin123`
- Username: `organizer` / Password: `organizer123`

---

## Events API

### GET /api/events
Returns a list of all events ordered by date.

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "AI Workshop",
    "date": "2026-03-15",
    "time": "10:00:00",
    "description": "Workshop on AI concepts",
    "status": "PLANNING"
  }
]
```

---

### GET /api/events/{id}
Returns a single event by ID.

**Response (200 OK):** Single event object.
**Response (404 Not Found):** Event not found.

---

### POST /api/events
Creates a new event.

**Request Body:**
```json
{
  "name": "New Conference",
  "date": "2026-06-10",
  "time": "09:00:00",
  "description": "Annual conference"
}
```

**Response (201 Created):** Created event object.
**Response (400 Bad Request):** Validation failed.

---

### PUT /api/events/{id}
Updates an existing event.

**Request Body:** Same as POST.
**Response (200 OK):** Updated event.
**Response (404 Not Found):** Event not found.

---

### DELETE /api/events/{id}
Deletes an event by ID.

**Response (200 OK):** Success.
**Response (404 Not Found):** Event not found.

---

## Attendees API

### GET /api/attendees
Returns all attendees.

**Response (200 OK):** Array of attendee objects.

---

### GET /api/attendees/{id}
Returns a single attendee.

**Response (200 OK):** Attendee object.

---

### POST /api/attendees
Registers a new attendee.

**Request Body:**
```json
{
  "name": "John Smith",
  "email": "john@example.com",
  "phone": "555-1234",
  "event": { "id": 1 }
}
```

**Response (201 Created):** Attendee with auto-generated REG/TKT IDs.
**Response (400 Bad Request):** Duplicate email or validation error.

---

### DELETE /api/attendees/{id}
Deletes an attendee.

**Response (200 OK):** Success.

---

## Vendors API

### GET /api/vendors
Returns all vendors.

### GET /api/vendors/{id}
Returns a single vendor.

### POST /api/vendors
Creates a vendor.

**Request Body:**
```json
{
  "name": "Sound Masters",
  "service": "Audio Visual",
  "email": "sound@example.com",
  "phone": "555-9876"
}
```

### PUT /api/vendors/{id}
Updates a vendor.

### DELETE /api/vendors/{id}
Deletes a vendor.

---

## Resources API

### GET /api/resources
Returns all resources.

### GET /api/resources/{id}
Returns a single resource.

### POST /api/resources
Creates a resource.

**Request Body:**
```json
{
  "name": "Projectors",
  "totalQuantity": 10
}
```

### PUT /api/resources/{id}
Updates a resource.

### DELETE /api/resources/{id}
Deletes a resource.

---

## Budget API

### GET /api/budgets/{eventId}
Returns budget and financial summary for an event.

**Response (200 OK):**
```json
{
  "eventId": 1,
  "totalBudget": 10000.00,
  "totalExpenses": 3500.00,
  "remainingBudget": 6500.00,
  "utilizationPercent": 35.00,
  "budgetExceeded": false
}
```

---

## Testing with Postman

1. Download and open Postman (https://www.postman.com).
2. Create a new request.
3. Set the method (GET, POST, PUT, DELETE).
4. Enter the URL, e.g., `http://localhost:8080/api/events`.
5. Go to the **Authorization** tab, select **Basic Auth**.
6. Enter username: `admin`, password: `admin123`.
7. For POST/PUT requests, go to **Body** tab, select **raw** and **JSON**.
8. Paste the request body JSON.
9. Click **Send**.
