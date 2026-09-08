package com.eventsphere.service;

import com.eventsphere.model.Event;
import com.eventsphere.model.Organizer;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceOwnershipTest {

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

    @Test
    void assertOwner_whenOtherOrganizer_throwsAccessDeniedException() {
        Organizer owner = new Organizer();
        owner.setUsername("alice");
        owner.setRole("ROLE_ORGANIZER");

        Event event = new Event();
        event.setId(1L);
        event.setOrganizer(owner);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        Organizer other = new Organizer();
        other.setUsername("bob");
        other.setRole("ROLE_ORGANIZER");
        when(organizerRepository.findByUsername("bob")).thenReturn(Optional.of(other));

        assertThrows(AccessDeniedException.class,
                () -> eventService.assertOwner(1L, "bob"));
    }

    @Test
    void assertOwner_whenSameOrganizer_doesNotThrow() {
        Organizer owner = new Organizer();
        owner.setUsername("alice");
        owner.setRole("ROLE_ORGANIZER");

        Event event = new Event();
        event.setId(1L);
        event.setOrganizer(owner);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertDoesNotThrow(() -> eventService.assertOwner(1L, "alice"));
    }

    @Test
    void assertOwner_whenAdmin_doesNotThrow() {
        Organizer owner = new Organizer();
        owner.setUsername("alice");
        owner.setRole("ROLE_ORGANIZER");

        Event event = new Event();
        event.setId(1L);
        event.setOrganizer(owner);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        Organizer admin = new Organizer();
        admin.setUsername("admin");
        admin.setRole("ROLE_ADMIN");
        when(organizerRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        assertDoesNotThrow(() -> eventService.assertOwner(1L, "admin"));
    }
}
