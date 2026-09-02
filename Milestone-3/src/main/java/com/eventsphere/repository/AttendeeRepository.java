package com.eventsphere.repository;

import com.eventsphere.model.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendeeRepository extends JpaRepository<Attendee, Long> {

    List<Attendee> findByEventIdOrderByNameAsc(Long eventId);

    boolean existsByEmailAndEventId(String email, Long eventId);

    Optional<Attendee> findByTicketId(String ticketId);

    List<Attendee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);
}
