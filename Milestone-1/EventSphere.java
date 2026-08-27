import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class EventSphere {

    // Represents one event
    static class Event {
        int eventId;
        String eventName;
        String eventDate;
        String eventTime;
        String venue;
        String status;
        ArrayList<ResourceAllocation> resourceList;

        Event(int eventId, String eventName, String eventDate, String eventTime) {
            this.eventId = eventId;
            this.eventName = eventName;
            this.eventDate = eventDate;
            this.eventTime = eventTime;
            this.venue = "Not Assigned";
            this.status = "Planning";
            this.resourceList = new ArrayList<>();
        }
    }

    // Represents a resource allocated to an event
    static class ResourceAllocation {
        String resourceName;
        int quantity;

        ResourceAllocation(String resourceName, int quantity) {
            this.resourceName = resourceName;
            this.quantity = quantity;
        }
    }

    static ArrayList<Event> eventList = new ArrayList<>();
    static ArrayList<String> venueList = new ArrayList<>();
    static HashMap<String, Integer> resourceList = new HashMap<>();
    static Scanner scanner = new Scanner(System.in);

    // Find an event using its ID
    static Event getEvent(int eventId) {
        for (Event event : eventList) {
            if (event.eventId == eventId) {
                return event;
            }
        }
        return null;
    }

    // Create a new event
    static void createEvent() {
        System.out.println("\n===== CREATE EVENT =====");

        int eventId = eventList.size() + 1;

        System.out.print("Enter Event Name: ");
        String eventName = scanner.nextLine();

        System.out.print("Enter Event Date: ");
        String eventDate = scanner.nextLine();

        System.out.print("Enter Event Time: ");
        String eventTime = scanner.nextLine();

        Event newEvent = new Event(eventId, eventName, eventDate, eventTime);
        eventList.add(newEvent);

        System.out.println("Event Created Successfully!");
    }

    // Display all events
    static void displayEvents() {
        System.out.println("\n===== ALL EVENTS =====");

        if (eventList.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        for (Event event : eventList) {
            System.out.println("----------------------------");
            System.out.println("Event ID   : " + event.eventId);
            System.out.println("Name       : " + event.eventName);
            System.out.println("Date       : " + event.eventDate);
            System.out.println("Time       : " + event.eventTime);
            System.out.println("Venue      : " + event.venue);
            System.out.println("Status     : " + event.status);
        }

        System.out.println("----------------------------");
    }

    // Search for an event
    static void searchEvent() {
        System.out.println("\n===== SEARCH EVENT =====");

        if (eventList.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.println("\nEvent Found");
        System.out.println("----------------------------");
        System.out.println("Event ID   : " + event.eventId);
        System.out.println("Name       : " + event.eventName);
        System.out.println("Date       : " + event.eventDate);
        System.out.println("Time       : " + event.eventTime);
        System.out.println("Venue      : " + event.venue);
        System.out.println("Status     : " + event.status);
        System.out.println("----------------------------");
    }

    // Modify an existing event
    static void modifyEvent() {
        System.out.println("\n===== MODIFY EVENT =====");

        displayEvents();

        if (eventList.isEmpty()) {
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.println("\nEnter new details");

        System.out.print("New Event Name: ");
        event.eventName = scanner.nextLine();

        System.out.print("New Event Date: ");
        event.eventDate = scanner.nextLine();

        System.out.print("New Event Time: ");
        event.eventTime = scanner.nextLine();

        System.out.println("Event Updated Successfully!");
    }

    // Delete an event
    static void removeEvent() {
        System.out.println("\n===== DELETE EVENT =====");

        displayEvents();

        if (eventList.isEmpty()) {
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        eventList.remove(event);

        System.out.println("Event Deleted Successfully!");
    }

    // Add a venue
    static void createVenue() {
        System.out.println("\n===== ADD VENUE =====");

        System.out.print("Enter Venue Name: ");
        String venueName = scanner.nextLine();

        if (venueList.contains(venueName)) {
            System.out.println("Venue already exists.");
        } else {
            venueList.add(venueName);
            System.out.println("Venue Added Successfully!");
        }
    }

    // Display available venues
    static void displayVenues() {
        System.out.println("\n===== AVAILABLE VENUES =====");

        if (venueList.isEmpty()) {
            System.out.println("No venues available.");
            return;
        }

        int number = 1;

        for (String venue : venueList) {
            System.out.println(number + " - " + venue);
            number++;
        }
    }

    // Assign a venue to an event
    static void chooseVenue() {
        System.out.println("\n===== ASSIGN VENUE =====");

        displayEvents();

        if (eventList.isEmpty()) {
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        displayVenues();

        if (venueList.isEmpty()) {
            return;
        }

        int venueNumber = readInt("Select Venue Number: ");

        if (venueNumber == -1) {
            return;
        }

        if (venueNumber < 1 || venueNumber > venueList.size()) {
            System.out.println("Invalid venue number.");
            return;
        }

        String selectedVenue = venueList.get(venueNumber - 1);

        // Check whether the venue is already booked for the same date and time
        for (Event otherEvent : eventList) {
            if (otherEvent.eventId != event.eventId
                    && otherEvent.venue.equals(selectedVenue)
                    && otherEvent.eventDate.equals(event.eventDate)
                    && otherEvent.eventTime.equals(event.eventTime)) {

                System.out.println("This venue is already booked.");
                return;
            }
        }

        event.venue = selectedVenue;

        System.out.println("Venue Assigned Successfully!");
    }

    // Add a resource
    static void createResource() {
        System.out.println("\n===== ADD RESOURCE =====");

        System.out.print("Enter Resource Name: ");
        String resourceName = scanner.nextLine();

        int amount = readInt("Enter Quantity: ");

        if (amount == -1) {
            return;
        }

        if (amount <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        resourceList.put(
                resourceName,
                resourceList.getOrDefault(resourceName, 0) + amount
        );

        System.out.println("Resource Added Successfully!");
    }

    // Display all resources
    static void displayResources() {
        System.out.println("\n===== RESOURCE LIST =====");

        if (resourceList.isEmpty()) {
            System.out.println("No resources available.");
            return;
        }

        for (Map.Entry<String, Integer> entry : resourceList.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }

    // Allocate a resource to an event
    static void giveResource() {
        System.out.println("\n===== ALLOCATE RESOURCE =====");

        displayEvents();

        if (eventList.isEmpty()) {
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        displayResources();

        if (resourceList.isEmpty()) {
            return;
        }

        System.out.print("Enter Resource Name: ");
        String resourceName = scanner.nextLine();

        if (!resourceList.containsKey(resourceName)) {
            System.out.println("Resource not found.");
            return;
        }

        int amount = readInt("Enter Required Quantity: ");

        if (amount == -1) {
            return;
        }

        if (amount <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        if (amount > resourceList.get(resourceName)) {
            System.out.println("Not enough resources available.");
            return;
        }

        resourceList.put(resourceName, resourceList.get(resourceName) - amount);

        event.resourceList.add(new ResourceAllocation(resourceName, amount));

        System.out.println("Resource Allocated Successfully!");
    }

    // Change event status
    static void changeStatus() {
        System.out.println("\n===== CHANGE EVENT STATUS =====");

        displayEvents();

        if (eventList.isEmpty()) {
            return;
        }

        int eventId = readInt("Enter Event ID: ");

        if (eventId == -1) {
            return;
        }

        Event event = getEvent(eventId);

        if (event == null) {
            System.out.println("Event not found.");
            return;
        }

        System.out.println("\n1. Planning");
        System.out.println("2. Confirmed");
        System.out.println("3. Completed");
        System.out.println("4. Cancelled");

        int choice = readInt("Select Status: ");

        if (choice == -1) {
            return;
        }

        switch (choice) {
            case 1:
                event.status = "Planning";
                break;

            case 2:
                event.status = "Confirmed";
                break;

            case 3:
                event.status = "Completed";
                break;

            case 4:
                event.status = "Cancelled";
                break;

            default:
                System.out.println("Invalid status.");
                return;
        }

        System.out.println("Event Status Updated!");
    }

    // Display complete event report
    static void showReport() {
        System.out.println("\n========== EVENT REPORT ==========");

        if (eventList.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        for (Event event : eventList) {
            System.out.println("\nEvent ID : " + event.eventId);
            System.out.println("Name     : " + event.eventName);
            System.out.println("Date     : " + event.eventDate);
            System.out.println("Time     : " + event.eventTime);
            System.out.println("Venue    : " + event.venue);
            System.out.println("Status   : " + event.status);

            System.out.println("Resources:");

            if (event.resourceList.isEmpty()) {
                System.out.println("No resources allocated.");
            } else {
                for (ResourceAllocation allocation : event.resourceList) {
                    System.out.println(
                            allocation.resourceName + " - " + allocation.quantity
                    );
                }
            }

            System.out.println("----------------------------------");
        }
    }

    // Main menu
    static void mainMenu() {
        while (true) {
            System.out.println("\n================================");
            System.out.println("       EVENTSPHERE SYSTEM");
            System.out.println("================================");
            System.out.println("1. Create Event");
            System.out.println("2. View Events");
            System.out.println("3. Search Event");
            System.out.println("4. Modify Event");
            System.out.println("5. Delete Event");
            System.out.println("6. Add Venue");
            System.out.println("7. View Venues");
            System.out.println("8. Assign Venue");
            System.out.println("9. Add Resource");
            System.out.println("10. View Resources");
            System.out.println("11. Allocate Resource");
            System.out.println("12. Change Event Status");
            System.out.println("13. Event Report");
            System.out.println("14. Exit");
            System.out.println("================================");

            System.out.print("Enter Your Choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createEvent();
                    break;

                case "2":
                    displayEvents();
                    break;

                case "3":
                    searchEvent();
                    break;

                case "4":
                    modifyEvent();
                    break;

                case "5":
                    removeEvent();
                    break;

                case "6":
                    createVenue();
                    break;

                case "7":
                    displayVenues();
                    break;

                case "8":
                    chooseVenue();
                    break;

                case "9":
                    createResource();
                    break;

                case "10":
                    displayResources();
                    break;

                case "11":
                    giveResource();
                    break;

                case "12":
                    changeStatus();
                    break;

                case "13":
                    showReport();
                    break;

                case "14":
                    System.out.println("Thank You for using EventSphere!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid Choice. Please try again.");
            }
        }
    }

    // Read an integer safely
    static int readInt(String message) {
        System.out.print(message);

        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return -1;
        }
    }

    // Program starts here
    public static void main(String[] args) {
        mainMenu();
    }
}
