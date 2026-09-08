package com.eventsphere.repository;

import com.eventsphere.model.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizerRepository extends JpaRepository<Organizer, Long> {

    Optional<Organizer> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
