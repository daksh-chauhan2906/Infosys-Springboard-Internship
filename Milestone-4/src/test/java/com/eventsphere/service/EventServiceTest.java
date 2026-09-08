package com.eventsphere.service;

import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Organizer;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.BudgetRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.ResourceRepository;
import com.eventsphere.repository.SponsorshipRepository;
import com.eventsphere.repository.VendorAssignmentRepository;
import com.eventsphere.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock private EventRepository eventRepository;
    @Mock private VenueRepository venueRepository;
    @Mock private ResourceAllocationRepository resourceAllocationRepository;
    @Mock private ResourceRepository resourceRepository;
    @Mock private OrganizerRepository organizerRepository;
    @Mock private AttendeeRepository attendeeRepository;
    @Mock private ExpenseRepository expenseRepository;
    @Mock private BudgetRepository budgetRepository;
    @Mock private SponsorshipRepository sponsorshipRepository;
    @Mock private VendorAssignmentRepository vendorAssignmentRepository;

    @InjectMocks
    private EventService eventService;

    private Organizer organizer(String username) {
        Organizer o = new Organizer();
        o.setUsername(username);
        o.setRole("ROLE_ORGANIZER");
        return o;
    }

    @Test
    void saveEvent_setsStatusToPlanning() {
        Event event = new Event();
        event.setName("Test Event");
        event.setStartDateTime(LocalDateTime.now().plusDays(1));
        event.setEndDateTime(LocalDateTime.now().plusDays(1).plusHours(2));

        Organizer org = organizer("alice");
        when(organizerRepository.findByUsername("alice")).thenReturn(Optional.of(org));
        when(eventRepository.findByRegistrationCode(anyString())).thenReturn(Optional.empty());
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event saved = eventService.save(event, "alice");

        assertEquals(EventStatus.PLANNING, saved.getStatus());
        assertEquals(org, saved.getOrganizer());
    }

    @Test
    void saveEvent_invalidDateRange_throwsException() {
        Event event = new Event();
        event.setName("Bad Event");
        event.setStartDateTime(LocalDateTime.of(2027, 6, 1, 14, 0));
        event.setEndDateTime(LocalDateTime.of(2027, 6, 1, 10, 0));

        assertThrows(IllegalArgumentException.class,
                () -> eventService.save(event, "alice"));
    }

    @Test
    void updateEvent_updatesCorrectFields() {
        Organizer org = organizer("alice");

        Event existing = new Event();
        existing.setId(1L);
        existing.setName("Old Name");
        existing.setStartDateTime(LocalDateTime.of(2027, 3, 1, 9, 0));
        existing.setEndDateTime(LocalDateTime.of(2027, 3, 1, 11, 0));
        existing.setStatus(EventStatus.PLANNING);
        existing.setOrganizer(org);

        Event form = new Event();
        form.setName("New Name");
        form.setStartDateTime(LocalDateTime.of(2027, 3, 5, 14, 0));
        form.setEndDateTime(LocalDateTime.of(2027, 3, 5, 17, 0));
        form.setDescription("Updated");
        form.setStatus(EventStatus.CONFIRMED);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event updated = eventService.update(1L, form, "alice");

        assertEquals("New Name", updated.getName());
        assertEquals(EventStatus.CONFIRMED, updated.getStatus());
        assertEquals("Updated", updated.getDescription());
    }

    @Test
    void deleteEvent_callsRepositoryDelete() {
        Organizer org = organizer("alice");

        Event event = new Event();
        event.setId(42L);
        event.setOrganizer(org);

        when(eventRepository.findById(42L)).thenReturn(Optional.of(event));
        when(resourceAllocationRepository.findByEventId(42L)).thenReturn(Collections.emptyList());

        eventService.delete(42L, "alice");

        verify(resourceAllocationRepository).deleteAllByEventId(42L);
        verify(eventRepository).deleteById(42L);
    }

    @Test
    void deleteEvent_byDifferentOrganizer_throwsAccessDeniedException() {
        Organizer owner = organizer("alice");

        Event event = new Event();
        event.setId(1L);
        event.setOrganizer(owner);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        Organizer other = organizer("bob");
        when(organizerRepository.findByUsername("bob")).thenReturn(Optional.of(other));

        // BUG-026 fix: assertOwner now throws AccessDeniedException (not IllegalStateException)
        assertThrows(AccessDeniedException.class,
                () -> eventService.delete(1L, "bob"));
    }

    @Test
    void assignVenue_whenTimeOverlapExists_throwsException() {
        Organizer org = organizer("alice");

        Event event = new Event();
        event.setId(1L);
        event.setStartDateTime(LocalDateTime.of(2026, 10, 1, 14, 0));
        event.setEndDateTime(LocalDateTime.of(2026, 10, 1, 16, 0));
        event.setOrganizer(org);

        Venue venue = new Venue();
        venue.setId(5L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(venueRepository.findById(5L)).thenReturn(Optional.of(venue));
        when(eventRepository.existsVenueConflict(5L,
                LocalDateTime.of(2026, 10, 1, 14, 0),
                LocalDateTime.of(2026, 10, 1, 16, 0), 1L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> eventService.assignVenue(1L, 5L, "alice"));
    }

    @Test
    void assignVenue_whenNoOverlap_savesVenue() {
        Organizer org = organizer("alice");

        Event event = new Event();
        event.setId(1L);
        event.setStartDateTime(LocalDateTime.of(2026, 10, 1, 14, 0));
        event.setEndDateTime(LocalDateTime.of(2026, 10, 1, 16, 0));
        event.setOrganizer(org);

        Venue venue = new Venue();
        venue.setId(5L);
        venue.setName("Main Hall");

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(venueRepository.findById(5L)).thenReturn(Optional.of(venue));
        when(eventRepository.existsVenueConflict(5L,
                LocalDateTime.of(2026, 10, 1, 14, 0),
                LocalDateTime.of(2026, 10, 1, 16, 0), 1L))
                .thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event result = eventService.assignVenue(1L, 5L, "alice");
        assertEquals(venue, result.getVenue());
    }

    @Test
    void updateStatus_completedEvent_throwsException() {
        Organizer org = organizer("alice");

        Event existing = new Event();
        existing.setId(1L);
        existing.setStatus(EventStatus.COMPLETED);
        existing.setOrganizer(org);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));

        // BUG-019 fix: COMPLETED events cannot change status
        assertThrows(IllegalStateException.class,
                () -> eventService.updateStatus(1L, EventStatus.PLANNING, "alice"));
    }

    @Test
    void updateStatus_changesOnlyStatusField() {
        Organizer org = organizer("alice");

        Event existing = new Event();
        existing.setId(1L);
        existing.setName("Test Event");
        existing.setStatus(EventStatus.PLANNING);
        existing.setOrganizer(org);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        Event result = eventService.updateStatus(1L, EventStatus.CONFIRMED, "alice");

        assertEquals(EventStatus.CONFIRMED, result.getStatus());
        assertEquals("Test Event", result.getName());
    }
}
