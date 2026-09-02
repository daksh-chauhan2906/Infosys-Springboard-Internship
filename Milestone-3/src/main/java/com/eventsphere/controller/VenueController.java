package com.eventsphere.controller;

import com.eventsphere.model.Venue;
import com.eventsphere.service.VenueService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    // GET /venues — list all venues
    @GetMapping
    public String listVenues(Model model) {
        model.addAttribute("venues", venueService.findAll());
        return "venues/list";
    }

    // GET /venues/new — show empty add form
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("venue", new Venue());
        return "venues/form";
    }

    // POST /venues — submit add form
    @PostMapping
    public String submitAddForm(@Valid Venue venue, BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "venues/form";
        }
        venueService.save(venue);
        redirectAttributes.addFlashAttribute("successMessage", "Venue created successfully.");
        return "redirect:/venues";
    }

    // GET /venues/{id}/edit — show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("venue", venueService.findById(id));
        return "venues/form";
    }

    // POST /venues/{id} — submit edit form
    @PostMapping("/{id}")
    public String submitEditForm(@PathVariable Long id, @Valid Venue venue,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "venues/form";
        }
        venueService.update(id, venue);
        redirectAttributes.addFlashAttribute("successMessage", "Venue updated successfully.");
        return "redirect:/venues";
    }

    // POST /venues/{id}/delete — delete venue
    @PostMapping("/{id}/delete")
    public String deleteVenue(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            venueService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Venue deleted successfully.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/venues";
    }
}
