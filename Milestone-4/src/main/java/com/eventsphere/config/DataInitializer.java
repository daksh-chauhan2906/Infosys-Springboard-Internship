package com.eventsphere.config;

import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Organizer;
import com.eventsphere.model.Resource;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.repository.ResourceRepository;
import com.eventsphere.repository.VenueRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class DataInitializer implements ApplicationRunner {

    private final VenueRepository venueRepository;
    private final ResourceRepository resourceRepository;
    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(VenueRepository venueRepository,
                           ResourceRepository resourceRepository,
                           EventRepository eventRepository,
                           OrganizerRepository organizerRepository,
                           PasswordEncoder passwordEncoder) {
        this.venueRepository = venueRepository;
        this.resourceRepository = resourceRepository;
        this.eventRepository = eventRepository;
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        // --- Seed default organizers ---
        if (organizerRepository.count() == 0) {
            Organizer admin = new Organizer();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("System Admin");
            admin.setEmail("admin@eventsphere.com");
            admin.setRole("ROLE_ADMIN");
            organizerRepository.save(admin);

            Organizer demo = new Organizer();
            demo.setUsername("organizer");
            demo.setPassword(passwordEncoder.encode("organizer123"));
            demo.setFullName("Demo Organizer");
            demo.setEmail("organizer@eventsphere.com");
            demo.setRole("ROLE_ORGANIZER");
            organizerRepository.save(demo);
        }

        // --- Seed venues ---
        if (venueRepository.count() == 0) {
            Venue v1 = new Venue();
            v1.setName("Main Auditorium");
            v1.setLocation("Building A, Ground Floor");
            v1.setCapacity(500);
            venueRepository.save(v1);

            Venue v2 = new Venue();
            v2.setName("Seminar Hall");
            v2.setLocation("Building B, First Floor");
            v2.setCapacity(100);
            venueRepository.save(v2);
        }

        // --- Seed resources ---
        if (resourceRepository.count() == 0) {
            Resource chairs = new Resource();
            chairs.setName("Chairs");
            chairs.setTotalQuantity(200);
            chairs.setAvailableQuantity(200);
            resourceRepository.save(chairs);

            Resource projectors = new Resource();
            projectors.setName("Projectors");
            projectors.setTotalQuantity(10);
            projectors.setAvailableQuantity(10);
            resourceRepository.save(projectors);

            Resource mics = new Resource();
            mics.setName("Microphones");
            mics.setTotalQuantity(20);
            mics.setAvailableQuantity(20);
            resourceRepository.save(mics);
        }

        // --- Back-fill existing events that have null startDateTime / endDateTime ---
        // This handles events created before the startDateTime/endDateTime columns were added.
        // We assign a placeholder start/end so the rows remain valid.
        // These events will show "MIGRATED" status in the UI until the organizer edits them.
        Organizer fallbackOrganizer = organizerRepository.findByUsername("admin").orElse(null);

        List<Event> allEvents = eventRepository.findAll();
        boolean anyPatched = false;

        for (Event event : allEvents) {
            boolean changed = false;

            // Fill missing startDateTime / endDateTime with a placeholder
            if (event.getStartDateTime() == null) {
                // Use the current date + 30 days at 09:00 as placeholder
                event.setStartDateTime(LocalDateTime.now().plusDays(30).withHour(9).withMinute(0).withSecond(0).withNano(0));
                changed = true;
            }
            if (event.getEndDateTime() == null) {
                // End = start + 2 hours
                event.setEndDateTime(event.getStartDateTime().plusHours(2));
                changed = true;
            }

            // Assign admin as organizer for legacy events that have no organizer
            if (event.getOrganizer() == null && fallbackOrganizer != null) {
                event.setOrganizer(fallbackOrganizer);
                changed = true;
            }

            // Generate a registration code if missing
            if (event.getRegistrationCode() == null || event.getRegistrationCode().isBlank()) {
                event.setRegistrationCode(generateUniqueCode());
                changed = true;
            }

            // Ensure status is set
            if (event.getStatus() == null) {
                event.setStatus(EventStatus.PLANNING);
                changed = true;
            }

            if (changed) {
                eventRepository.save(event);
                anyPatched = true;
            }
        }

        if (anyPatched) {
            System.out.println("[DataInitializer] Patched existing events with placeholder startDateTime/endDateTime and registrationCode.");
        }
    }

    private String generateUniqueCode() {
        // Simple loop to ensure uniqueness (very rare collision)
        for (int i = 0; i < 20; i++) {
            String code = "EV-" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 6);
            if (eventRepository.findByRegistrationCode(code).isEmpty()) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique registration code during migration.");
    }
}
