package com.eventsphere.repository;

import com.eventsphere.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrderByStartDateTimeAsc();

    List<Event> findByNameContainingIgnoreCaseOrderByStartDateTimeAsc(String name);

    List<Event> findByStartDateTimeGreaterThanEqualOrderByStartDateTimeAsc(LocalDateTime from);

    List<Event> findByOrganizerUsernameOrderByStartDateTimeAsc(String username);

    Optional<Event> findByRegistrationCode(String registrationCode);

    @Query("SELECT COUNT(e) > 0 FROM Event e " +
           "WHERE e.venue.id = :venueId " +
           "AND e.id <> :excludeId " +
           "AND e.startDateTime < :newEnd " +
           "AND e.endDateTime > :newStart")
    boolean existsVenueConflict(@Param("venueId") Long venueId,
                                @Param("newStart") LocalDateTime newStart,
                                @Param("newEnd") LocalDateTime newEnd,
                                @Param("excludeId") Long excludeId);
}
