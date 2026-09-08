package com.eventsphere.controller;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Attendee;
import com.eventsphere.service.AttendeeService;
import com.eventsphere.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendeeService attendeeService;
    private final EventService eventService;

    public AttendanceController(AttendeeService attendeeService, EventService eventService) {
        this.attendeeService = attendeeService;
        this.eventService = eventService;
    }

    // BUG-021 fix: show only the organizer's own events
    @GetMapping
    public String showSelectEvent(Model model, Principal principal) {
        model.addAttribute("events", eventService.findByOrganizer(principal.getName())); // BUG-021 fix
        return "attendance/select-event";
    }

    // BUG-010 fix: assertOwner before showing check-in form
    @GetMapping("/event/{eventId}")
    public String showCheckInForm(@PathVariable Long eventId, Model model, Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-010 fix
        model.addAttribute("event", eventService.findById(eventId));
        return "attendance/check-in";
    }

    // BUG-010 fix: assertOwner before processing check-in
    @PostMapping("/event/{eventId}/checkin")
    public String processCheckIn(@PathVariable Long eventId,
                                  @RequestParam String ticketId,
                                  Model model, Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-010 fix
        model.addAttribute("event", eventService.findById(eventId));
        try {
            Attendee attendee = attendeeService.checkIn(eventId, ticketId);
            model.addAttribute("successMessage", "Attendance marked successfully.");
            model.addAttribute("attendee", attendee);
        } catch (ResourceNotFoundException e) {
            model.addAttribute("errorMessage", e.getMessage());
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "attendance/check-in";
    }
}
