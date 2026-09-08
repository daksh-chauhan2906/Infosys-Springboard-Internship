package com.eventsphere.controller;

import com.eventsphere.model.Organizer;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/venues")
public class VenueController {

    private final VenueService venueService;
    private final OrganizerRepository organizerRepository;

    public VenueController(VenueService venueService, OrganizerRepository organizerRepository) {
        this.venueService = venueService;
        this.organizerRepository = organizerRepository;
    }

    private void requireAdmin(Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org == null || !"ROLE_ADMIN".equals(org.getRole())) {
            throw new AccessDeniedException("Only administrators can manage venues.");
        }
    }

    @GetMapping
    public String listVenues(Model model, Principal principal) {
        model.addAttribute("venues", venueService.findAll());
        // Let template know if admin (to show Edit/Delete buttons)
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        model.addAttribute("isAdmin", org != null && "ROLE_ADMIN".equals(org.getRole()));
        return "venues/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model, Principal principal) {
        requireAdmin(principal); // BUG-004 fix
        model.addAttribute("venue", new Venue());
        return "venues/form";
    }

    @PostMapping
    public String submitAddForm(@Valid Venue venue, BindingResult bindingResult,
                                RedirectAttributes redirectAttributes, Principal principal) {
        requireAdmin(principal); // BUG-004 fix
        if (bindingResult.hasErrors()) {
            return "venues/form";
        }
        venueService.save(venue);
        redirectAttributes.addFlashAttribute("successMessage", "Venue created successfully.");
        return "redirect:/venues";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        requireAdmin(principal); // BUG-004 fix
        model.addAttribute("venue", venueService.findById(id));
        return "venues/form";
    }

    @PostMapping("/{id}")
    public String submitEditForm(@PathVariable Long id, @Valid Venue venue,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes, Principal principal) {
        requireAdmin(principal); // BUG-004 fix
        if (bindingResult.hasErrors()) {
            return "venues/form";
        }
        venueService.update(id, venue);
        redirectAttributes.addFlashAttribute("successMessage", "Venue updated successfully.");
        return "redirect:/venues";
    }

    @PostMapping("/{id}/delete")
    public String deleteVenue(@PathVariable Long id, RedirectAttributes redirectAttributes,
                              Principal principal) {
        requireAdmin(principal); // BUG-004 fix
        try {
            venueService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Venue deleted successfully.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/venues";
    }
}
