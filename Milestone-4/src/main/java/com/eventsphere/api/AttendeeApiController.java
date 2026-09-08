package com.eventsphere.api;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Attendee;
import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.repository.AttendeeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendees")
public class AttendeeApiController {

    private final AttendeeRepository attendeeRepository;

    public AttendeeApiController(AttendeeRepository attendeeRepository) {
        this.attendeeRepository = attendeeRepository;
    }

    @GetMapping
    public List<Attendee> getAll() {
        return attendeeRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Attendee> getById(@PathVariable Long id) {
        Attendee attendee = attendeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + id));
        return ResponseEntity.ok(attendee);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Attendee attendee, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Validation failed"));
        }
        if (attendee.getEvent() != null && attendeeRepository.existsByEmailAndEventId(
                attendee.getEmail(), attendee.getEvent().getId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered for this event"));
        }
        long count = attendeeRepository.count() + 1;
        attendee.setRegistrationId("REG" + (1000 + count));
        attendee.setTicketId("TKT" + (1000 + count));
        attendee.setAttendanceStatus(AttendanceStatus.REGISTERED);
        return ResponseEntity.status(HttpStatus.CREATED).body(attendeeRepository.save(attendee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!attendeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attendee not found with id: " + id);
        }
        attendeeRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
