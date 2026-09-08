package com.eventsphere.service;

import com.eventsphere.model.Organizer;
import com.eventsphere.repository.OrganizerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizerService(OrganizerRepository organizerRepository,
                             PasswordEncoder passwordEncoder) {
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Organizer register(Organizer organizer) {
        // BUG-014/015 fix: normalize blank/empty email to null.
        // This prevents: (a) uniqueness check being bypassed for blank input,
        // and (b) two empty-string emails colliding on the DB unique constraint.
        if (organizer.getEmail() != null && organizer.getEmail().isBlank()) {
            organizer.setEmail(null);
        }

        if (organizerRepository.existsByUsername(organizer.getUsername())) {
            throw new IllegalStateException("Username '" + organizer.getUsername() + "' is already taken.");
        }
        if (organizer.getEmail() != null
                && organizerRepository.existsByEmail(organizer.getEmail())) {
            throw new IllegalStateException("An account with this email already exists.");
        }
        organizer.setPassword(passwordEncoder.encode(organizer.getPassword()));
        organizer.setRole("ROLE_ORGANIZER");
        return organizerRepository.save(organizer);
    }

    public Organizer findByUsername(String username) {
        return organizerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Organizer not found: " + username));
    }
}
