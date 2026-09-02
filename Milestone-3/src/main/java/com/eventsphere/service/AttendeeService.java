
package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Attendee;
import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Event;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AttendeeService {

    private final AttendeeRepository attendeeRepository;
    private final EventRepository eventRepository;

    public AttendeeService(AttendeeRepository attendeeRepository,
                           EventRepository eventRepository) {
        this.attendeeRepository = attendeeRepository;
        this.eventRepository = eventRepository;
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

    public List<Attendee> search(String query) {
        return attendeeRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    @Transactional
    public Attendee register(Attendee attendee) {
        // Duplicate check
        if (attendeeRepository.existsByEmailAndEventId(attendee.getEmail(), attendee.getEvent().getId())) {
            throw new IllegalStateException("This email is already registered for this event.");
        }

        // Generate IDs
        long count = attendeeRepository.count() + 1;
        attendee.setRegistrationId("REG" + (1000 + count));
        attendee.setTicketId("TKT" + (1000 + count));
        attendee.setAttendanceStatus(AttendanceStatus.REGISTERED);

        return attendeeRepository.save(attendee);
    }

    @Transactional
    public Attendee checkIn(Long eventId, String ticketId) {
        Attendee attendee = attendeeRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid Ticket ID."));

        // Ticket must belong to this event
        if (!attendee.getEvent().getId().equals(eventId)) {
            throw new ResourceNotFoundException("Invalid Ticket ID.");
        }

        if (attendee.getAttendanceStatus() == AttendanceStatus.CHECKED_IN) {
            throw new IllegalStateException("This attendee is already checked in.");
        }

        attendee.setAttendanceStatus(AttendanceStatus.CHECKED_IN);
        return attendeeRepository.save(attendee);
    }
}
