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

    // 1. GET /events — list events with optional search
    @GetMapping
    public String listEvents(@RequestParam(required = false) String search, Model model) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("events", eventService.searchByName(search));
        } else {
            model.addAttribute("events", eventService.findAll());
        }
        model.addAttribute("search", search);
        return "events/list";
    }

    // 2. GET /events/new — show create form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("statuses", EventStatus.values());
        model.addAttribute("venues", venueService.findAll());
        return "events/form";
    }

    // 3. POST /events — submit create form
    @PostMapping
    public String createEvent(@Valid Event event, BindingResult bindingResult,
                              Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", EventStatus.values());
            model.addAttribute("venues", venueService.findAll());
            return "events/form";
        }
        eventService.save(event);
        redirectAttributes.addFlashAttribute("successMessage", "Event created successfully.");
        return "redirect:/events";
    }

    // 4. GET /events/{id} — show event detail
    @GetMapping("/{id}")
    public String showEventDetail(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.findById(id));
        return "events/detail";
    }

    // 5. GET /events/{id}/edit — show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.findById(id));
        model.addAttribute("statuses", EventStatus.values());
        model.addAttribute("venues", venueService.findAll());
        return "events/form";
    }

    // 6. POST /events/{id} — submit edit form
    @PostMapping("/{id}")
    public String updateEvent(@PathVariable Long id, @Valid Event event,
                              BindingResult bindingResult, Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", EventStatus.values());
            model.addAttribute("venues", venueService.findAll());
            return "events/form";
        }
        eventService.update(id, event);
        redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully.");
        return "redirect:/events/" + id;
    }

    // 7. POST /events/{id}/delete — delete event
    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        eventService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Event deleted successfully.");
        return "redirect:/events";
    }

    // 8. POST /events/{id}/status — update event status
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status,
                               Model model, RedirectAttributes redirectAttributes) {
        try {
            EventStatus statusEnum = EventStatus.valueOf(status);
            eventService.updateStatus(id, statusEnum);
            redirectAttributes.addFlashAttribute("successMessage", "Event status updated successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "Invalid status value: " + status);
            model.addAttribute("event", eventService.findById(id));
            return "events/detail";
        }
    }

    // 9. GET /events/{id}/assign-venue — show venue assignment form
    @GetMapping("/{id}/assign-venue")
    public String showAssignVenueForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.findById(id));
        model.addAttribute("venues", venueService.findAll());
        return "events/assign-venue";
    }

    // 10. POST /events/{id}/assign-venue — submit venue assignment
    @PostMapping("/{id}/assign-venue")
    public String assignVenue(@PathVariable Long id, @RequestParam Long venueId,
                              Model model, RedirectAttributes redirectAttributes) {
        try {
            eventService.assignVenue(id, venueId);
            redirectAttributes.addFlashAttribute("successMessage", "Venue assigned successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", eventService.findById(id));
            model.addAttribute("venues", venueService.findAll());
            return "events/assign-venue";
        }
    }

    // 11. GET /events/{id}/allocate-resource — show resource allocation form
    @GetMapping("/{id}/allocate-resource")
    public String showAllocateResourceForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.findById(id));
        model.addAttribute("resources", resourceService.findAll());
        return "events/allocate-resource";
    }

    // 12. POST /events/{id}/allocate-resource — submit resource allocation
    @PostMapping("/{id}/allocate-resource")
    public String allocateResource(@PathVariable Long id, @RequestParam Long resourceId,
                                   @RequestParam int quantity, Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            resourceService.allocate(id, resourceId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Resource allocated successfully.");
            return "redirect:/events/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("event", eventService.findById(id));
            model.addAttribute("resources", resourceService.findAll());
            return "events/allocate-resource";
        }
    }

    // 13. POST /events/{id}/deallocate/{allocationId} — remove a resource allocation
    @PostMapping("/{id}/deallocate/{allocationId}")
    public String deallocateResource(@PathVariable Long id, @PathVariable Long allocationId,
                                     RedirectAttributes redirectAttributes) {
        resourceService.deallocate(allocationId);
        redirectAttributes.addFlashAttribute("successMessage", "Resource deallocated successfully.");
        return "redirect:/events/" + id;
    }
}
