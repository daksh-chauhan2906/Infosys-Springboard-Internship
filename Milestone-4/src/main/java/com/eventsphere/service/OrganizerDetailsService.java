package com.eventsphere.service;

import com.eventsphere.model.Organizer;
import com.eventsphere.repository.OrganizerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class OrganizerDetailsService implements UserDetailsService {

    private final OrganizerRepository organizerRepository;

    public OrganizerDetailsService(OrganizerRepository organizerRepository) {
        this.organizerRepository = organizerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Organizer organizer = organizerRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new User(
                organizer.getUsername(),
                organizer.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(organizer.getRole()))
        );
    }
}
