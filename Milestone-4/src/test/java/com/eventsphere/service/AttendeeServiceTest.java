package com.eventsphere.service;

import com.eventsphere.model.Attendee;
import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Event;
import com.eventsphere.model.NotificationType;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendeeServiceTest {

    @Mock
    private AttendeeRepository attendeeRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AttendeeService attendeeService;

    private Event testEvent(Long id) {
        Event event = new Event();
        event.setId(id);
        event.setName("Test Event");
        return event;
    }

    @Test
    void register_generatesRegistrationAndTicketId() {
        Event event = testEvent(1L);
        Attendee attendee = new Attendee();
        attendee.setName("Alice");
        attendee.setEmail("alice@example.com");
        attendee.setEvent(event);

        when(attendeeRepository.existsByEmailAndEventId("alice@example.com", 1L)).thenReturn(false);
        // UUID-based generation: findByRegistrationId and findByTicketId return empty = ID is available
        when(attendeeRepository.findByRegistrationId(anyString())).thenReturn(Optional.empty());
        when(attendeeRepository.findByTicketId(anyString())).thenReturn(Optional.empty());
        when(attendeeRepository.save(any(Attendee.class))).thenAnswer(inv -> inv.getArgument(0));
        when(notificationService.create(anyString(), any(NotificationType.class), anyString()))
            .thenReturn(null);

        Attendee saved = attendeeService.register(attendee);

        // The new service generates UUID-based IDs: "REG" + 6 uppercase hex chars = 9 chars total
        assertNotNull(saved.getRegistrationId());
        assertTrue(saved.getRegistrationId().startsWith("REG"),
            "Registration ID should start with REG but was: " + saved.getRegistrationId());
        assertEquals(9, saved.getRegistrationId().length(),
            "Registration ID should be 9 chars (REG + 6) but was: " + saved.getRegistrationId());

        assertNotNull(saved.getTicketId());
        assertTrue(saved.getTicketId().startsWith("TKT"),
            "Ticket ID should start with TKT but was: " + saved.getTicketId());
        assertEquals(9, saved.getTicketId().length(),
            "Ticket ID should be 9 chars (TKT + 6) but was: " + saved.getTicketId());

        assertEquals(AttendanceStatus.REGISTERED, saved.getAttendanceStatus());
    }

    @Test
    void register_duplicateEmail_throwsException() {
        Event event = testEvent(1L);
        Attendee attendee = new Attendee();
        attendee.setEmail("alice@example.com");
        attendee.setEvent(event);

        when(attendeeRepository.existsByEmailAndEventId("alice@example.com", 1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> attendeeService.register(attendee));
    }

    @Test
    void checkIn_marksAttendeeAsCheckedIn() {
        Event event = testEvent(1L);
        Attendee attendee = new Attendee();
        attendee.setId(5L);
        attendee.setTicketId("TKT1001");
        attendee.setEvent(event);
        attendee.setAttendanceStatus(AttendanceStatus.REGISTERED);

        when(attendeeRepository.findByTicketId("TKT1001")).thenReturn(Optional.of(attendee));
        when(attendeeRepository.save(any(Attendee.class))).thenAnswer(inv -> inv.getArgument(0));

        Attendee result = attendeeService.checkIn(1L, "TKT1001");

        assertEquals(AttendanceStatus.CHECKED_IN, result.getAttendanceStatus());
    }

    @Test
    void checkIn_alreadyCheckedIn_throwsException() {
        Event event = testEvent(1L);
        Attendee attendee = new Attendee();
        attendee.setTicketId("TKT1001");
        attendee.setEvent(event);
        attendee.setAttendanceStatus(AttendanceStatus.CHECKED_IN);

        when(attendeeRepository.findByTicketId("TKT1001")).thenReturn(Optional.of(attendee));

        assertThrows(IllegalStateException.class, () -> attendeeService.checkIn(1L, "TKT1001"));
    }
}
