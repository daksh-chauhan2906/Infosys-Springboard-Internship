package com.eventsphere.controller;

import com.eventsphere.model.Attendee;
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

@Controller
@RequestMapping("/attendees")
public class AttendeeController {

    private final AttendeeService attendeeService;
    private final EventService eventService;

    public AttendeeController(AttendeeService attendeeService, EventService eventService) {
        this.attendeeService = attendeeService;
        this.eventService = eventService;
    }

    // GET /attendees — list all attendees with optional search
    @GetMapping
    public String listAttendees(@RequestParam(required = false) String search, Model model) {
        if (search != null && !search.trim().isEmpty()) {
            model.addAttribute("attendees", attendeeService.search(search));
        } else {
            model.addAttribute("attendees", attendeeService.findAll());
        }
        model.addAttribute("search", search);
        return "attendees/list";
    }

    // GET /attendees/register — show registration form
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("attendee", new Attendee());
        model.addAttribute("events", eventService.findAll());
        return "attendees/register";
    }

    // POST /attendees/register — submit registration
    @PostMapping("/register")
    public String submitRegister(@Valid Attendee attendee, BindingResult bindingResult,
                                 Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("events", eventService.findAll());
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
            model.addAttribute("events", eventService.findAll());
            return "attendees/register";
        }
    }

    // GET /attendees/success — show registration success page
    @GetMapping("/success")
    public String registrationSuccess() {
        return "attendees/success";
    }

    // GET /attendees/{id} — view attendee details
    @GetMapping("/{id}")
    public String viewAttendee(@PathVariable Long id, Model model) {
        model.addAttribute("attendee", attendeeService.findById(id));
        return "attendees/detail";
    }

    // GET /attendees/event/{eventId} — view attendees for a specific event
    @GetMapping("/event/{eventId}")
    public String listByEvent(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("attendees", attendeeService.findByEventId(eventId));
        return "attendees/by-event";
    }

    // GET /attendees/{id}/ticket — view ticket
    @GetMapping("/{id}/ticket")
    public String viewTicket(@PathVariable Long id, Model model) {
        model.addAttribute("attendee", attendeeService.findById(id));
        return "attendees/ticket";
    }
}
