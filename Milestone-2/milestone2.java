import java.util.ArrayList;
import java.util.Scanner;

class Attendee {

    private String registrationId;
    private String name;
    private String email;
    private String phone;
    private String ticketId;
    private boolean checkedIn;

    public Attendee(String registrationId, String name, String email,
                    String phone, String ticketId) {

        this.registrationId = registrationId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.ticketId = ticketId;
        this.checkedIn = false;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getTicketId() {
        return ticketId;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public void markCheckedIn() {
        checkedIn = true;
    }
}


class Vendor {

    private int vendorId;
    private String vendorName;
    private String service;

    public Vendor(int vendorId, String vendorName, String service) {

        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.service = service;
    }

    public int getVendorId() {
        return vendorId;
    }

    public String getVendorName() {
        return vendorName;
    }

    public String getService() {
        return service;
    }
}


class Event {

    private int eventId;
    private String eventName;

    private ArrayList<Attendee> attendees;
    private ArrayList<Vendor> assignedVendors;

    public Event(int eventId, String eventName) {

        this.eventId = eventId;
        this.eventName = eventName;

        attendees = new ArrayList<>();
        assignedVendors = new ArrayList<>();
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public ArrayList<Attendee> getAttendees() {
        return attendees;
    }

    public ArrayList<Vendor> getAssignedVendors() {
        return assignedVendors;
    }

    public void addAttendee(Attendee attendee) {
        attendees.add(attendee);
    }

    public void addVendor(Vendor vendor) {
        assignedVendors.add(vendor);
    }
}


public class EventSphere {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Event> eventCollection = new ArrayList<>();
    static ArrayList<Vendor> vendorCollection = new ArrayList<>();

    static int nextTicketNumber = 1001;


    public static void main(String[] args) {

        loadInitialEvents();

        boolean running = true;

        while (running) {

            displayMenu();

            int choice = readInteger("Enter your choice: ");

            switch (choice) {

                case 1:
                    registerAttendee();
                    break;

                case 2:
                    showAttendees();
                    break;

                case 3:
                    recordAttendance();
                    break;

                case 4:
                    registerVendor();
                    break;

                case 5:
                    showVendors();
                    break;

                case 6:
                    assignVendorToEvent();
                    break;

                case 7:
                    generateReport();
                    break;

                case 8:
                    running = false;
                    System.out.println("\nThank You for using EventSphere!");
                    break;

                default:
                    System.out.println("\nInvalid Choice!");
            }
        }

        scanner.close();
    }


    public static void loadInitialEvents() {

        Event firstEvent = new Event(1, "AI Workshop");
        Event secondEvent = new Event(2, "Python Bootcamp");

        eventCollection.add(firstEvent);
        eventCollection.add(secondEvent);
    }


    public static void displayMenu() {

        System.out.println();
        System.out.println("======================================");
        System.out.println("          EVENTSPHERE MILESTONE 2");
        System.out.println("======================================");
        System.out.println("1. Register Attendee");
        System.out.println("2. View Attendees");
        System.out.println("3. Mark Attendance");
        System.out.println("4. Add Vendor");
        System.out.println("5. View Vendors");
        System.out.println("6. Assign Vendor");
        System.out.println("7. Event Report");
        System.out.println("8. Exit");
        System.out.println("======================================");
    }


    public static void displayEvents() {

        System.out.println("\nAvailable Events");
        System.out.println("----------------------------");

        if (eventCollection.size() == 0) {

            System.out.println("No events available.");
            return;
        }

        for (Event event : eventCollection) {

            System.out.println(
                    event.getEventId()
                    + " - "
                    + event.getEventName()
            );
        }

        System.out.println("----------------------------");
    }


    public static Event searchEvent(int id) {

        for (Event event : eventCollection) {

            if (event.getEventId() == id) {
                return event;
            }
        }

        return null;
    }


    public static void registerAttendee() {

        System.out.println("\n===== ATTENDEE REGISTRATION =====");

        displayEvents();

        int eventId = readInteger("Enter Event ID: ");

        Event selectedEvent = searchEvent(eventId);

        if (selectedEvent == null) {

            System.out.println("Event not found.");
            return;
        }

        String registrationId = readText("Registration ID: ");
        String name = readText("Name: ");
        String email = readText("Email: ");
        String phone = readText("Phone: ");

        boolean alreadyRegistered = checkExistingAttendee(
                selectedEvent,
                email
        );

        if (alreadyRegistered) {

            System.out.println("This email is already registered for this event.");
            return;
        }

        String ticketId = createTicket();

        Attendee newAttendee = new Attendee(
                registrationId,
                name,
                email,
                phone,
                ticketId
        );

        selectedEvent.addAttendee(newAttendee);

        System.out.println("\nRegistration Successful!");
        System.out.println("Event      : " + selectedEvent.getEventName());
        System.out.println("Name       : " + name);
        System.out.println("Ticket ID  : " + ticketId);
    }


    public static boolean checkExistingAttendee(
            Event event,
            String email) {

        for (Attendee attendee : event.getAttendees()) {

            if (attendee.getEmail().equalsIgnoreCase(email)) {

                return true;
            }
        }

        return false;
    }


    public static String createTicket() {

        String ticket = "TKT" + nextTicketNumber;

        nextTicketNumber++;

        return ticket;
    }


    public static void showAttendees() {

        System.out.println("\n===== ATTENDEE LIST =====");

        displayEvents();

        int eventId = readInteger("Enter Event ID: ");

        Event selectedEvent = searchEvent(eventId);

        if (selectedEvent == null) {

            System.out.println("Event not found.");
            return;
        }

        ArrayList<Attendee> attendeeList =
                selectedEvent.getAttendees();

        if (attendeeList.size() == 0) {

            System.out.println("No attendees registered for this event.");
            return;
        }

        System.out.println("\nEvent: " + selectedEvent.getEventName());
        System.out.println("----------------------------------------");

        for (Attendee attendee : attendeeList) {

            System.out.println(
                    "Registration ID : "
                    + attendee.getRegistrationId()
            );

            System.out.println(
                    "Name             : "
                    + attendee.getName()
            );

            System.out.println(
                    "Email            : "
                    + attendee.getEmail()
            );

            System.out.println(
                    "Phone            : "
                    + attendee.getPhone()
            );

            System.out.println(
                    "Ticket           : "
                    + attendee.getTicketId()
            );

            if (attendee.isCheckedIn()) {

                System.out.println("Attendance       : Checked In");

            } else {

                System.out.println("Attendance       : Not Checked In");
            }

            System.out.println("----------------------------------------");
        }
    }


    public static void recordAttendance() {

        System.out.println("\n===== ATTENDANCE =====");

        displayEvents();

        int eventId = readInteger("Enter Event ID: ");

        Event selectedEvent = searchEvent(eventId);

        if (selectedEvent == null) {

            System.out.println("Event not found.");
            return;
        }

        if (selectedEvent.getAttendees().size() == 0) {

            System.out.println("No attendees registered.");
            return;
        }

        String ticketId = readText("Enter Ticket ID: ");

        for (Attendee attendee : selectedEvent.getAttendees()) {

            if (attendee.getTicketId().equalsIgnoreCase(ticketId)) {

                if (attendee.isCheckedIn()) {

                    System.out.println(
                            "This attendee is already checked in."
                    );

                } else {

                    attendee.markCheckedIn();

                    System.out.println(
                            "Attendance marked successfully."
                    );

                    System.out.println(
                            "Attendee: " + attendee.getName()
                    );
                }

                return;
            }
        }

        System.out.println("Invalid Ticket ID.");
    }


    public static void registerVendor() {

        System.out.println("\n===== ADD VENDOR =====");

        int vendorId = readInteger("Vendor ID: ");

        Vendor existingVendor = searchVendor(vendorId);

        if (existingVendor != null) {

            System.out.println("Vendor ID already exists.");
            return;
        }

        String vendorName = readText("Vendor Name: ");
        String service = readText("Service Provided: ");

        Vendor newVendor = new Vendor(
                vendorId,
                vendorName,
                service
        );

        vendorCollection.add(newVendor);

        System.out.println("Vendor Added Successfully!");
    }


    public static Vendor searchVendor(int vendorId) {

        for (Vendor vendor : vendorCollection) {

            if (vendor.getVendorId() == vendorId) {

                return vendor;
            }
        }

        return null;
    }


    public static void showVendors() {

        System.out.println("\n===== VENDOR LIST =====");

        if (vendorCollection.size() == 0) {

            System.out.println("No vendors registered.");
            return;
        }

        for (Vendor vendor : vendorCollection) {

            System.out.println(
                    "Vendor ID : " + vendor.getVendorId()
            );

            System.out.println(
                    "Name      : " + vendor.getVendorName()
            );

            System.out.println(
                    "Service   : " + vendor.getService()
            );

            System.out.println("--------------------------------");
        }
    }


    public static void assignVendorToEvent() {

        System.out.println("\n===== ASSIGN VENDOR =====");

        if (vendorCollection.size() == 0) {

            System.out.println("No vendors available.");
            return;
        }

        displayEvents();

        int eventId = readInteger("Enter Event ID: ");

        Event selectedEvent = searchEvent(eventId);

        if (selectedEvent == null) {

            System.out.println("Event not found.");
            return;
        }

        showVendors();

        int vendorId = readInteger("Enter Vendor ID: ");

        Vendor selectedVendor = searchVendor(vendorId);

        if (selectedVendor == null) {

            System.out.println("Vendor not found.");
            return;
        }

        boolean alreadyAssigned =
                checkVendorAssignment(
                        selectedEvent,
                        selectedVendor
                );

        if (alreadyAssigned) {

            System.out.println(
                    "This vendor is already assigned to the event."
            );

            return;
        }

        selectedEvent.addVendor(selectedVendor);

        System.out.println(
                "Vendor Assigned Successfully!"
        );

        System.out.println(
                selectedVendor.getVendorName()
                + " -> "
                + selectedEvent.getEventName()
        );
    }


    public static boolean checkVendorAssignment(
            Event event,
            Vendor vendor) {

        for (Vendor assignedVendor :
                event.getAssignedVendors()) {

            if (assignedVendor.getVendorId()
                    == vendor.getVendorId()) {

                return true;
            }
        }

        return false;
    }


    public static void generateReport() {

        System.out.println("\n");
        System.out.println("======================================");
        System.out.println("          EVENTSPHERE REPORT");
        System.out.println("======================================");

        if (eventCollection.size() == 0) {

            System.out.println("No events available.");
            return;
        }

        for (Event event : eventCollection) {

            System.out.println("\nEvent ID   : "
                    + event.getEventId());

            System.out.println("Event Name : "
                    + event.getEventName());

            System.out.println(
                    "Registrations : "
                    + event.getAttendees().size()
            );

            int presentCount =
                    countCheckedIn(event);

            System.out.println(
                    "Checked In    : "
                    + presentCount
            );

            int absentCount =
                    event.getAttendees().size()
                    - presentCount;

            System.out.println(
                    "Not Checked In: "
                    + absentCount
            );

            System.out.println("\nAssigned Vendors:");

            if (event.getAssignedVendors().size() == 0) {

                System.out.println("No vendors assigned.");

            } else {

                for (Vendor vendor :
                        event.getAssignedVendors()) {

                    System.out.println(
                            "- "
                            + vendor.getVendorName()
                            + " | "
                            + vendor.getService()
                    );
                }
            }

            System.out.println("--------------------------------------");
        }
    }


    public static int countCheckedIn(Event event) {

        int count = 0;

        for (Attendee attendee :
                event.getAttendees()) {

            if (attendee.isCheckedIn()) {

                count++;
            }
        }

        return count;
    }


    public static int readInteger(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }


    public static String readText(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            if (value.length() > 0) {

                return value;
            }

            System.out.println(
                    "This field cannot be empty."
            );
        }
    }
}