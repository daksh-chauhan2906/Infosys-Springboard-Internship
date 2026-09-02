package com.eventsphere.repository;

import com.eventsphere.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrderByDateAsc();

    List<Event> findByNameContainingIgnoreCaseOrderByDateAsc(String name);

    List<Event> findByDateGreaterThanEqualOrderByDateAsc(LocalDate date);

    boolean existsByVenueIdAndDateAndTimeAndIdNot(Long venueId, LocalDate date, LocalTime time, Long excludeId);
}
