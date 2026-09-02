package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private VenueRepository venueRepository;

    @Mock
    private ResourceAllocationRepository resourceAllocationRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void saveEvent_setsStatusToPlanning() {
        Event event = new Event();
        event.setName("Test Event");
        event.setDate(LocalDate.now().plusDays(1));
        event.setTime(LocalTime.of(10, 0));
        event.setStatus(EventStatus.CONFIRMED);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event saved = eventService.save(event);

        assertEquals(EventStatus.PLANNING, saved.getStatus());
    }

    @Test
    void updateEvent_updatesCorrectFields() {
        Event existing = new Event();
        existing.setId(1L);
        existing.setName("Old Name");
        existing.setDate(LocalDate.now());
        existing.setTime(LocalTime.of(9, 0));
        existing.setStatus(EventStatus.PLANNING);

        Event form = new Event();
        form.setName("New Name");
        form.setDate(LocalDate.now().plusDays(5));
        form.setTime(LocalTime.of(14, 0));
        form.setDescription("Updated description");
        form.setStatus(EventStatus.CONFIRMED);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event updated = eventService.update(1L, form);

        assertEquals("New Name", updated.getName());
        assertEquals(EventStatus.CONFIRMED, updated.getStatus());
        assertEquals("Updated description", updated.getDescription());
    }

    @Test
    void deleteEvent_callsRepositoryDelete() {
        eventService.delete(42L);

        verify(resourceAllocationRepository).deleteAllByEventId(42L);
        verify(eventRepository).deleteById(42L);
    }

    @Test
    void assignVenue_whenConflictExists_throwsException() {
        Event event = new Event();
        event.setId(1L);
        event.setDate(LocalDate.of(2026, 10, 1));
        event.setTime(LocalTime.of(10, 0));

        Venue venue = new Venue();
        venue.setId(5L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(venueRepository.findById(5L)).thenReturn(Optional.of(venue));
        when(eventRepository.existsByVenueIdAndDateAndTimeAndIdNot(5L,
                LocalDate.of(2026, 10, 1), LocalTime.of(10, 0), 1L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class, () -> eventService.assignVenue(1L, 5L));
    }

    @Test
    void assignVenue_whenNoConflict_savesVenue() {
        Event event = new Event();
        event.setId(1L);
        event.setDate(LocalDate.of(2026, 10, 1));
        event.setTime(LocalTime.of(10, 0));

        Venue venue = new Venue();
        venue.setId(5L);
        venue.setName("Main Hall");

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(venueRepository.findById(5L)).thenReturn(Optional.of(venue));
        when(eventRepository.existsByVenueIdAndDateAndTimeAndIdNot(5L,
                LocalDate.of(2026, 10, 1), LocalTime.of(10, 0), 1L))
                .thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.assignVenue(1L, 5L);

        assertEquals(venue, result.getVenue());
    }

    @Test
    void updateStatus_changesOnlyStatusField() {
        Event existing = new Event();
        existing.setId(1L);
        existing.setName("Test Event");
        existing.setStatus(EventStatus.PLANNING);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateStatus(1L, EventStatus.CONFIRMED);

        assertEquals(EventStatus.CONFIRMED, result.getStatus());
        assertEquals("Test Event", result.getName());
    }
}
