package com.eventsphere.service;

import com.eventsphere.model.Organizer;
import com.eventsphere.repository.OrganizerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizerServiceTest {

    @Mock
    private OrganizerRepository organizerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private OrganizerService organizerService;

    @Test
    void register_newOrganizer_succeeds() {
        Organizer organizer = new Organizer();
        organizer.setUsername("alice");
        organizer.setPassword("password123");
        organizer.setFullName("Alice Smith");
        organizer.setEmail("alice@example.com"); // email set so existsByEmail is actually called

        when(organizerRepository.existsByUsername("alice")).thenReturn(false);
        when(organizerRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPwd");
        when(organizerRepository.save(any(Organizer.class))).thenAnswer(inv -> inv.getArgument(0));

        Organizer result = organizerService.register(organizer);

        assertEquals("ROLE_ORGANIZER", result.getRole());
        assertEquals("encodedPwd", result.getPassword());
    }

    @Test
    void register_duplicateUsername_throwsException() {
        Organizer organizer = new Organizer();
        organizer.setUsername("alice");
        organizer.setPassword("password123");
        organizer.setFullName("Alice Smith");

        when(organizerRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> organizerService.register(organizer));
    }

    @Test
    void register_duplicateEmail_throwsException() {
        Organizer organizer = new Organizer();
        organizer.setUsername("alice");
        organizer.setPassword("password123");
        organizer.setFullName("Alice Smith");
        organizer.setEmail("alice@example.com");

        when(organizerRepository.existsByUsername("alice")).thenReturn(false);
        when(organizerRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> organizerService.register(organizer));
    }
}
