package com.eventsphere.controller;

import com.eventsphere.model.Attendee;
import com.eventsphere.model.Event;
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
@RequestMapping("/register")
public class PublicRegistrationController {

    private final EventService eventService;
    private final AttendeeService attendeeService;

    public PublicRegistrationController(EventService eventService, AttendeeService attendeeService) {
        this.eventService = eventService;
        this.attendeeService = attendeeService;
    }

    /** Step 1: Enter event registration code */
    @GetMapping
    public String showCodeEntry() {
        return "public/enter-code";
    }

    /** Step 2: Look up event by code and show registration form */
    @GetMapping("/{code}")
    public String showRegistrationForm(@PathVariable String code, Model model) {
        try {
            Event event = eventService.findByRegistrationCode(code);
            model.addAttribute("event", event);
            model.addAttribute("attendee", new Attendee());
            return "public/register";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Invalid or unknown registration code: " + code);
            return "public/enter-code";
        }
    }

    /** Step 3: Submit registration */
    @PostMapping("/{code}")
    public String submitRegistration(@PathVariable String code,
                                     @Valid Attendee attendee,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Event event;
        try {
            event = eventService.findByRegistrationCode(code);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Invalid registration code.");
            return "public/enter-code";
        }

        // Always link attendee to the event from the code
        attendee.setEvent(event);

        if (bindingResult.hasErrors()) {
            model.addAttribute("event", event);
            return "public/register";
        }

        try {
            Attendee saved = attendeeService.register(attendee);
            redirectAttributes.addFlashAttribute("attendeeName", saved.getName());
            redirectAttributes.addFlashAttribute("registrationId", saved.getRegistrationId());
            redirectAttributes.addFlashAttribute("ticketId", saved.getTicketId());
            redirectAttributes.addFlashAttribute("eventName", saved.getEvent().getName());
            redirectAttributes.addFlashAttribute("eventStart",
                    saved.getEvent().getStartDateTime() != null
                            ? saved.getEvent().getStartDateTime().toString() : "");
            redirectAttributes.addFlashAttribute("venueName",
                    saved.getEvent().getVenue() != null
                            ? saved.getEvent().getVenue().getName() : "TBD");
            return "redirect:/register/success";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", event);
            return "public/register";
        }
    }

    /** Step 4: Registration success page */
    @GetMapping("/success")
    public String registrationSuccess() {
        return "public/success";
    }
}
