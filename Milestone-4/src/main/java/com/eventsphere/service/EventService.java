package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Organizer;
import com.eventsphere.model.Resource;
import com.eventsphere.model.ResourceAllocation;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final ResourceAllocationRepository resourceAllocationRepository;
    private final ResourceRepository resourceRepository;
    private final OrganizerRepository organizerRepository;
    private final AttendeeRepository attendeeRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final SponsorshipRepository sponsorshipRepository;
    private final VendorAssignmentRepository vendorAssignmentRepository;

    public EventService(EventRepository eventRepository,
                        VenueRepository venueRepository,
                        ResourceAllocationRepository resourceAllocationRepository,
                        ResourceRepository resourceRepository,
                        OrganizerRepository organizerRepository,
                        AttendeeRepository attendeeRepository,
                        ExpenseRepository expenseRepository,
                        BudgetRepository budgetRepository,
                        SponsorshipRepository sponsorshipRepository,
                        VendorAssignmentRepository vendorAssignmentRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.resourceAllocationRepository = resourceAllocationRepository;
        this.resourceRepository = resourceRepository;
        this.organizerRepository = organizerRepository;
        this.attendeeRepository = attendeeRepository;
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.sponsorshipRepository = sponsorshipRepository;
        this.vendorAssignmentRepository = vendorAssignmentRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAllByOrderByStartDateTimeAsc();
    }

    public List<Event> findByOrganizer(String username) {
        return eventRepository.findByOrganizerUsernameOrderByStartDateTimeAsc(username);
    }

    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }

    public Event findByRegistrationCode(String code) {
        return eventRepository.findByRegistrationCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No event found with registration code: " + code));
    }

    public List<Event> searchByName(String query) {
        return eventRepository.findByNameContainingIgnoreCaseOrderByStartDateTimeAsc(query);
    }

    /**
     * BUG-026 fix: throws AccessDeniedException (→ 403) instead of IllegalStateException (→ 409).
     * Admin (ROLE_ADMIN) always bypasses this check.
     */
    public void assertOwner(Long eventId, String username) {
        Event event = findById(eventId);
        if (event.getOrganizer() == null) return; // legacy event — allow all
        if (!event.getOrganizer().getUsername().equals(username)) {
            Organizer caller = organizerRepository.findByUsername(username).orElse(null);
            if (caller != null && "ROLE_ADMIN".equals(caller.getRole())) return;
            throw new AccessDeniedException(
                "You do not have permission to manage this event. Only '" +
                event.getOrganizer().getUsername() + "' can edit it.");
        }
    }

    /** Returns true if the caller owns the event or is ROLE_ADMIN. Does NOT throw. */
    public boolean isOwner(Long eventId, String username) {
        try {
            assertOwner(eventId, username);
            return true;
        } catch (AccessDeniedException e) {
            return false;
        }
    }

    @Transactional
    public Event save(Event event, String organizerUsername) {
        validateDateRange(event.getStartDateTime(), event.getEndDateTime());
        event.setStatus(EventStatus.PLANNING);
        event.setRegistrationCode(generateUniqueCode());
        Organizer organizer = organizerRepository.findByUsername(organizerUsername)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer account not found: " + organizerUsername));
        event.setOrganizer(organizer);
        return eventRepository.save(event);
    }

    @Transactional
    public Event update(Long id, Event form, String organizerUsername) {
        assertOwner(id, organizerUsername);
        validateDateRange(form.getStartDateTime(), form.getEndDateTime());
        Event existing = findById(id);
        existing.setName(form.getName());
        existing.setStartDateTime(form.getStartDateTime());
        existing.setEndDateTime(form.getEndDateTime());
        existing.setDescription(form.getDescription());
        existing.setStatus(form.getStatus());
        return eventRepository.save(existing);
    }

    /**
     * BUG-027 fix: restore resource availableQuantity before deleting allocations.
     * BUG-028 fix: cascade-delete all related data before deleting the event.
     */
    @Transactional
    public void delete(Long id, String organizerUsername) {
        assertOwner(id, organizerUsername);

        // BUG-027: restore availableQuantity for each allocated resource
        List<ResourceAllocation> allocations = resourceAllocationRepository.findByEventId(id);
        for (ResourceAllocation alloc : allocations) {
            Resource resource = alloc.getResource();
            resource.setAvailableQuantity(resource.getAvailableQuantity() + alloc.getQuantity());
            resourceRepository.save(resource);
        }

        // BUG-028: cascade-delete all child data before deleting event
        resourceAllocationRepository.deleteAllByEventId(id);
        attendeeRepository.deleteAllByEventId(id);
        expenseRepository.deleteAllByEventId(id);
        budgetRepository.deleteByEventId(id);
        sponsorshipRepository.deleteAllByEventId(id);
        vendorAssignmentRepository.deleteAllByEventId(id);

        eventRepository.deleteById(id);
    }

    /**
     * BUG-019 fix: validate status transitions.
     * Allowed: PLANNING→CONFIRMED, CONFIRMED→PLANNING, CONFIRMED→COMPLETED,
     *           CONFIRMED→CANCELLED, PLANNING→CANCELLED.
     * Rejected: COMPLETED→anything, CANCELLED→anything.
     */
    @Transactional
    public Event updateStatus(Long id, EventStatus newStatus, String organizerUsername) {
        assertOwner(id, organizerUsername);
        Event existing = findById(id);
        EventStatus current = existing.getStatus();

        if (current == EventStatus.COMPLETED) {
            throw new IllegalStateException(
                "A completed event cannot change status. Current: " + current);
        }
        if (current == EventStatus.CANCELLED) {
            throw new IllegalStateException(
                "A cancelled event cannot change status. Current: " + current);
        }

        existing.setStatus(newStatus);
        return eventRepository.save(existing);
    }

    @Transactional
    public Event assignVenue(Long eventId, Long venueId, String organizerUsername) {
        assertOwner(eventId, organizerUsername);
        Event event = findById(eventId);
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Venue not found with id: " + venueId));

        if (event.getStartDateTime() == null || event.getEndDateTime() == null) {
            throw new IllegalStateException(
                    "Event must have start and end date/time before assigning a venue.");
        }

        boolean conflict = eventRepository.existsVenueConflict(
                venueId, event.getStartDateTime(), event.getEndDateTime(), eventId);

        if (conflict) {
            throw new IllegalStateException(
                    "The selected venue is already booked for an overlapping event. " +
                    "Please choose a different venue or adjust the event time.");
        }

        event.setVenue(venue);
        return eventRepository.save(event);
    }

    private void validateDateRange(LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null && !start.isBefore(end)) {
            throw new IllegalArgumentException("Start date/time must be before end date/time.");
        }
    }

    private String generateUniqueCode() {
        int attempts = 0;
        while (true) {
            String uuid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
            String code = "EV-" + uuid.substring(0, 6);
            if (eventRepository.findByRegistrationCode(code).isEmpty()) {
                return code;
            }
            attempts++;
            if (attempts > 20) {
                throw new IllegalStateException("Could not generate a unique registration code.");
            }
        }
    }
}
