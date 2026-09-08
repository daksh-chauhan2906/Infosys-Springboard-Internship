package com.eventsphere.controller;

import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.service.EventService;
import com.eventsphere.service.ResourceService;
import com.eventsphere.service.VenueService;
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
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final VenueService venueService;
    private final ResourceService resourceService;

    public EventController(EventService eventService,
                           VenueService venueService,
                           ResourceService resourceService) {
        this.eventService = eventService;
        this.venueService = venueService;
        this.resourceService = resourceService;
    }

    @GetMapping
    public String listEvents(@RequestParam(required = false) String search,
                             Model model, Principal principal) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("events", eventService.searchByName(search));
        } else {
            model.addAttribute("events", eventService.findAll());
        }
        model.addAttribute("search", search);
        return "events/list";
    }

    @GetMapping("/mine")
    public String myEvents(Model model, Principal principal) {
        model.addAttribute("events", eventService.findByOrganizer(principal.getName()));
        return "events/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("statuses", EventStatus.values());
        return "events/form";
    }

    @PostMapping
    public String createEvent(@Valid Event event, BindingResult bindingResult,
                              Model model, RedirectAttributes redirectAttributes,
                              Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", EventStatus.values());
            return "events/form";
        }
        try {
            // BUG-002 fix: catch both IllegalArgumentException AND any other service exception
            eventService.save(event, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Event created successfully.");
            return "redirect:/events";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("statuses", EventStatus.values());
            return "events/form";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Event could not be created: " + e.getMessage());
            model.addAttribute("statuses", EventStatus.values());
            return "events/form";
        }
    }

    @GetMapping("/{id}")
    public String showEventDetail(@PathVariable Long id, Model model, Principal principal) {
        Event event = eventService.findById(id);
        model.addAttribute("event", event);
        model.addAttribute("isOwner", eventService.isOwner(id, principal.getName()));
        return "events/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        eventService.assertOwner(id, principal.getName());
        Event event = eventService.findById(id);
        model.addAttribute("event", event);
        model.addAttribute("statuses", EventStatus.values());
        return "events/form";
    }

    @PostMapping("/{id}")
    public String updateEvent(@PathVariable Long id, @Valid Event event,
                              BindingResult bindingResult, Model model,
                              RedirectAttributes redirectAttributes, Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", EventStatus.values());
            return "events/form";
        }
        try {
            eventService.update(id, event, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("statuses", EventStatus.values());
            return "events/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes,
                              Principal principal) {
        eventService.delete(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Event deleted.");
        return "redirect:/events";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status,
                               Model model, RedirectAttributes redirectAttributes,
                               Principal principal) {
        try {
            EventStatus statusEnum = EventStatus.valueOf(status);
            eventService.updateStatus(id, statusEnum, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Status updated.");
            return "redirect:/events/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", eventService.findById(id));
            model.addAttribute("isOwner", eventService.isOwner(id, principal.getName()));
            return "events/detail";
        }
    }

    @GetMapping("/{id}/assign-venue")
    public String showAssignVenueForm(@PathVariable Long id, Model model, Principal principal) {
        eventService.assertOwner(id, principal.getName());
        model.addAttribute("event", eventService.findById(id));
        model.addAttribute("venues", venueService.findAll());
        return "events/assign-venue";
    }

    @PostMapping("/{id}/assign-venue")
    public String assignVenue(@PathVariable Long id, @RequestParam Long venueId,
                              Model model, RedirectAttributes redirectAttributes,
                              Principal principal) {
        try {
            eventService.assignVenue(id, venueId, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Venue assigned successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", eventService.findById(id));
            model.addAttribute("venues", venueService.findAll());
            return "events/assign-venue";
        }
    }

    @GetMapping("/{id}/allocate-resource")
    public String showAllocateResourceForm(@PathVariable Long id, Model model, Principal principal) {
        eventService.assertOwner(id, principal.getName());
        model.addAttribute("event", eventService.findById(id));
        model.addAttribute("resources", resourceService.findAll());
        return "events/allocate-resource";
    }

    // BUG-003 fix: add Principal + assertOwner
    @PostMapping("/{id}/allocate-resource")
    public String allocateResource(@PathVariable Long id,
                                   @RequestParam Long resourceId,
                                   @RequestParam int quantity,
                                   @RequestParam(defaultValue = "0") int bufferBefore,
                                   @RequestParam(defaultValue = "0") int bufferAfter,
                                   Model model, RedirectAttributes redirectAttributes,
                                   Principal principal) {
        eventService.assertOwner(id, principal.getName()); // BUG-003 fix
        try {
            resourceService.allocate(id, resourceId, quantity, bufferBefore, bufferAfter);
            redirectAttributes.addFlashAttribute("successMessage", "Resource allocated successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", eventService.findById(id));
            model.addAttribute("resources", resourceService.findAll());
            return "events/allocate-resource";
        }
    }

    // BUG-001 fix: add Principal + assertOwner
    @PostMapping("/{id}/deallocate/{allocationId}")
    public String deallocateResource(@PathVariable Long id, @PathVariable Long allocationId,
                                     RedirectAttributes redirectAttributes,
                                     Principal principal) {
        eventService.assertOwner(id, principal.getName()); // BUG-001 fix
        resourceService.deallocate(allocationId);
        redirectAttributes.addFlashAttribute("successMessage", "Resource deallocated.");
        return "redirect:/events/" + id;
    }
}
