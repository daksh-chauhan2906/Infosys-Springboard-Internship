package com.eventsphere.repository;

import com.eventsphere.model.Attendee;
import com.eventsphere.model.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendeeRepository extends JpaRepository<Attendee, Long> {

    List<Attendee> findByEventIdOrderByNameAsc(Long eventId);

    boolean existsByEmailAndEventId(String email, Long eventId);

    Optional<Attendee> findByTicketId(String ticketId);

    Optional<Attendee> findByRegistrationId(String registrationId);

    List<Attendee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

    long countByAttendanceStatus(AttendanceStatus status);

    long countByEventIdAndAttendanceStatus(Long eventId, AttendanceStatus status);

    // BUG-028 fix: needed for cascade event deletion
    @Modifying
    @Transactional
    void deleteAllByEventId(Long eventId);

    // BUG-022 fix: per-organizer attendee count for scoped views
    List<Attendee> findByEventOrganizerUsername(String username);
}
