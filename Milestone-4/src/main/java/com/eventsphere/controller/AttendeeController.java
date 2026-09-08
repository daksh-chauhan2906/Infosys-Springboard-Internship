package com.eventsphere.controller;

import com.eventsphere.model.Attendee;
import com.eventsphere.model.Organizer;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.service.AttendeeService;
import com.eventsphere.service.EventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/attendees")
public class AttendeeController {

    private final AttendeeService attendeeService;
    private final EventService eventService;
    private final OrganizerRepository organizerRepository;

    public AttendeeController(AttendeeService attendeeService, EventService eventService,
                              OrganizerRepository organizerRepository) {
        this.attendeeService = attendeeService;
        this.eventService = eventService;
        this.organizerRepository = organizerRepository;
    }

    // BUG-022 fix: non-admin sees only their own events' attendees
    @GetMapping
    public String listAttendees(@RequestParam(required = false) String search,
                                Model model, Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        boolean isAdmin = org != null && "ROLE_ADMIN".equals(org.getRole());

        if (search != null && !search.trim().isEmpty()) {
            model.addAttribute("attendees", attendeeService.search(search));
        } else if (isAdmin) {
            model.addAttribute("attendees", attendeeService.findAll());
        } else {
            // BUG-022 fix: scope to current organizer's events
            model.addAttribute("attendees", attendeeService.findByOrganizerUsername(principal.getName()));
        }
        model.addAttribute("search", search);
        return "attendees/list";
    }

    @GetMapping("/register")
    public String showRegisterForm(@RequestParam(required = false) Long eventId,
                                   Model model, Principal principal) {
        Attendee attendee = new Attendee();
        if (eventId != null) {
            try {
                attendee.setEvent(eventService.findById(eventId));
            } catch (Exception ignored) {}
        }
        model.addAttribute("attendee", attendee);
        // Show only this organizer's events in the dropdown
        model.addAttribute("events", eventService.findByOrganizer(principal.getName()));
        model.addAttribute("preSelectedEventId", eventId);
        return "attendees/register";
    }

    @PostMapping("/register")
    public String submitRegister(@Valid Attendee attendee, BindingResult bindingResult,
                                 Model model, RedirectAttributes redirectAttributes,
                                 Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("events", eventService.findByOrganizer(principal.getName()));
            return "attendees/register";
        }
        try {
            Attendee saved = attendeeService.register(attendee);
            redirectAttributes.addFlashAttribute("registrationId", saved.getRegistrationId());
            redirectAttributes.addFlashAttribute("ticketId", saved.getTicketId());
            redirectAttributes.addFlashAttribute("eventName", saved.getEvent().getName());
            redirectAttributes.addFlashAttribute("attendeeName", saved.getName());
            return "redirect:/attendees/success";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("events", eventService.findByOrganizer(principal.getName()));
            return "attendees/register";
        }
    }

    @GetMapping("/success")
    public String registrationSuccess() {
        return "attendees/success";
    }

    @GetMapping("/{id}")
    public String viewAttendee(@PathVariable Long id, Model model) {
        model.addAttribute("attendee", attendeeService.findById(id));
        return "attendees/detail";
    }

    @GetMapping("/event/{eventId}")
    public String listByEvent(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("attendees", attendeeService.findByEventId(eventId));
        return "attendees/by-event";
    }

    @GetMapping("/{id}/ticket")
    public String viewTicket(@PathVariable Long id, Model model) {
        model.addAttribute("attendee", attendeeService.findById(id));
        return "attendees/ticket";
    }
}
