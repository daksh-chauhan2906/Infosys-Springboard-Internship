package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class VenueService {

    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;

    public VenueService(VenueRepository venueRepository, EventRepository eventRepository) {
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
    }

    public List<Venue> findAll() {
        return venueRepository.findAll();
    }

    public Venue findById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
    }

    @Transactional
    public Venue save(Venue venue) {
        return venueRepository.save(venue);
    }

    @Transactional
    public Venue update(Long id, Venue form) {
        Venue existing = findById(id);
        existing.setName(form.getName());
        existing.setLocation(form.getLocation());
        existing.setCapacity(form.getCapacity());
        return venueRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        List<Event> allEvents = eventRepository.findAll();
        for (Event event : allEvents) {
            if (event.getVenue() != null && event.getVenue().getId().equals(id)) {
                throw new IllegalStateException(
                        "Cannot delete venue because it is assigned to one or more events.");
            }
        }
        venueRepository.deleteById(id);
    }

    public boolean isVenueAvailable(Long venueId, LocalDate date, LocalTime time, Long excludeEventId) {
        return !eventRepository.existsByVenueIdAndDateAndTimeAndIdNot(venueId, date, time, excludeEventId);
    }
}
