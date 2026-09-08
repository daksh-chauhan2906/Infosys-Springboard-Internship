package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Attendee;
import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.NotificationType;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AttendeeService {

    private final AttendeeRepository attendeeRepository;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    public AttendeeService(AttendeeRepository attendeeRepository,
                           EventRepository eventRepository,
                           NotificationService notificationService) {
        this.attendeeRepository = attendeeRepository;
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
    }

    public List<Attendee> findAll() {
        return attendeeRepository.findAll();
    }

    public Attendee findById(Long id) {
        return attendeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + id));
    }

    public List<Attendee> findByEventId(Long eventId) {
        return attendeeRepository.findByEventIdOrderByNameAsc(eventId);
    }

    public List<Attendee> findByOrganizerUsername(String username) {
        return attendeeRepository.findByEventOrganizerUsername(username);
    }

    public List<Attendee> search(String query) {
        return attendeeRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    @Transactional
    public Attendee register(Attendee attendee) {
        Event event = attendee.getEvent();

        // BUG-023 fix: reject registration for cancelled or completed events
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new IllegalStateException("This event has been cancelled. Registration is not available.");
        }
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new IllegalStateException("This event has already completed. Registration is closed.");
        }

        if (attendeeRepository.existsByEmailAndEventId(attendee.getEmail(), event.getId())) {
            throw new IllegalStateException("This email is already registered for this event.");
        }

        attendee.setRegistrationId(generateUniqueRegistrationId());
        attendee.setTicketId(generateUniqueTicketId());
        attendee.setAttendanceStatus(AttendanceStatus.REGISTERED);
        Attendee saved = attendeeRepository.save(attendee);
        notificationService.create(
            "Registration successful. Ticket " + saved.getTicketId() + " generated for " + saved.getName() + ".",
            NotificationType.REGISTRATION, saved.getEmail());
        return saved;
    }

    @Transactional
    public Attendee checkIn(Long eventId, String ticketId) {
        Attendee attendee = attendeeRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid Ticket ID."));
        if (!attendee.getEvent().getId().equals(eventId)) {
            throw new ResourceNotFoundException("Invalid Ticket ID.");
        }
        if (attendee.getAttendanceStatus() == AttendanceStatus.CHECKED_IN) {
            throw new IllegalStateException("This attendee is already checked in.");
        }
        attendee.setAttendanceStatus(AttendanceStatus.CHECKED_IN);
        return attendeeRepository.save(attendee);
    }

    private String generateUniqueRegistrationId() {
        for (int i = 0; i < 20; i++) {
            String id = "REG" + randomSuffix();
            if (attendeeRepository.findByRegistrationId(id).isEmpty()) {
                return id;
            }
        }
        throw new IllegalStateException("Could not generate a unique Registration ID.");
    }

    private String generateUniqueTicketId() {
        for (int i = 0; i < 20; i++) {
            String id = "TKT" + randomSuffix();
            if (attendeeRepository.findByTicketId(id).isEmpty()) {
                return id;
            }
        }
        throw new IllegalStateException("Could not generate a unique Ticket ID.");
    }

    private String randomSuffix() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 6);
    }
}
