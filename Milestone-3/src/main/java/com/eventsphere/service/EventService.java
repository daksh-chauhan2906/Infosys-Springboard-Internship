package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final ResourceAllocationRepository resourceAllocationRepository;

    public EventService(EventRepository eventRepository,
                        VenueRepository venueRepository,
                        ResourceAllocationRepository resourceAllocationRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.resourceAllocationRepository = resourceAllocationRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAllByOrderByDateAsc();
    }

    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }

    public List<Event> searchByName(String query) {
        return eventRepository.findByNameContainingIgnoreCaseOrderByDateAsc(query);
    }

    @Transactional
    public Event save(Event event) {
        event.setStatus(EventStatus.PLANNING);
        return eventRepository.save(event);
    }

    @Transactional
    public Event update(Long id, Event form) {
        Event existing = findById(id);
        existing.setName(form.getName());
        existing.setDate(form.getDate());
        existing.setTime(form.getTime());
        existing.setDescription(form.getDescription());
        existing.setStatus(form.getStatus());
        return eventRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        resourceAllocationRepository.deleteAllByEventId(id);
        eventRepository.deleteById(id);
    }

    @Transactional
    public Event updateStatus(Long id, EventStatus status) {
        Event existing = findById(id);
        existing.setStatus(status);
        return eventRepository.save(existing);
    }

    @Transactional
    public Event assignVenue(Long eventId, Long venueId) {
        Event event = findById(eventId);
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + venueId));

        boolean conflict = eventRepository.existsByVenueIdAndDateAndTimeAndIdNot(
                venueId, event.getDate(), event.getTime(), eventId);

        if (conflict) {
            throw new IllegalStateException(
                    "Venue is already booked for another event on the selected date and time.");
        }

        event.setVenue(venue);
        return eventRepository.save(event);
    }
}
