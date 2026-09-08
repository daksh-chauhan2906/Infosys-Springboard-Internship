package com.eventsphere.controller;

import com.eventsphere.model.Organizer;
import com.eventsphere.model.Sponsor;
import com.eventsphere.model.Sponsorship;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.service.EventService;
import com.eventsphere.service.SponsorService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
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
@RequestMapping("/sponsors")
public class SponsorController {

    private final SponsorService sponsorService;
    private final EventService eventService;
    private final OrganizerRepository organizerRepository;

    public SponsorController(SponsorService sponsorService, EventService eventService,
                              OrganizerRepository organizerRepository) {
        this.sponsorService = sponsorService;
        this.eventService = eventService;
        this.organizerRepository = organizerRepository;
    }

    private void requireAdmin(Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org == null || !"ROLE_ADMIN".equals(org.getRole())) {
            throw new AccessDeniedException("Only administrators can manage sponsors.");
        }
    }

    // Sponsor CRUD — admin only (BUG-006 fix)
    @GetMapping
    public String listSponsors(Model model, Principal principal) {
        model.addAttribute("sponsors", sponsorService.findAllSponsors());
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        model.addAttribute("isAdmin", org != null && "ROLE_ADMIN".equals(org.getRole()));
        return "sponsors/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model, Principal principal) {
        requireAdmin(principal);
        model.addAttribute("sponsor", new Sponsor());
        return "sponsors/form";
    }

    @PostMapping
    public String addSponsor(@Valid Sponsor sponsor, BindingResult bindingResult,
                              RedirectAttributes redirectAttributes, Principal principal) {
        requireAdmin(principal);
        if (bindingResult.hasErrors()) return "sponsors/form";
        sponsorService.saveSponsor(sponsor);
        redirectAttributes.addFlashAttribute("successMessage", "Sponsor added successfully.");
        return "redirect:/sponsors";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        requireAdmin(principal);
        model.addAttribute("sponsor", sponsorService.findSponsorById(id));
        return "sponsors/form";
    }

    @PostMapping("/{id}")
    public String updateSponsor(@PathVariable Long id, @Valid Sponsor sponsor,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes,
                                 Principal principal) {
        requireAdmin(principal);
        if (bindingResult.hasErrors()) return "sponsors/form";
        sponsorService.updateSponsor(id, sponsor);
        redirectAttributes.addFlashAttribute("successMessage", "Sponsor updated successfully.");
        return "redirect:/sponsors";
    }

    @PostMapping("/{id}/delete")
    public String deleteSponsor(@PathVariable Long id, RedirectAttributes redirectAttributes,
                                 Principal principal) {
        requireAdmin(principal);
        sponsorService.deleteSponsor(id);
        redirectAttributes.addFlashAttribute("successMessage", "Sponsor deleted successfully.");
        return "redirect:/sponsors";
    }

    // Sponsorship management — event ownership required (BUG-009 fix)
    @GetMapping("/event/{eventId}")
    public String viewEventSponsorships(@PathVariable Long eventId, Model model, Principal principal) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("sponsorships", sponsorService.findSponsorshipsByEventId(eventId));
        model.addAttribute("totalAmount", sponsorService.getTotalSponsorshipAmount(eventId));
        model.addAttribute("allSponsors", sponsorService.findAllSponsors());
        model.addAttribute("sponsorshipForm", new Sponsorship());
        model.addAttribute("isOwner", eventService.isOwner(eventId, principal.getName()));
        return "sponsors/event-sponsorships";
    }

    @PostMapping("/event/{eventId}/add")
    public String addSponsorship(@PathVariable Long eventId, @RequestParam Long sponsorId,
                                  @Valid Sponsorship sponsorship, BindingResult bindingResult,
                                  Model model, RedirectAttributes redirectAttributes,
                                  Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-009 fix
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", eventService.findById(eventId));
            model.addAttribute("sponsorships", sponsorService.findSponsorshipsByEventId(eventId));
            model.addAttribute("totalAmount", sponsorService.getTotalSponsorshipAmount(eventId));
            model.addAttribute("allSponsors", sponsorService.findAllSponsors());
            model.addAttribute("sponsorshipForm", sponsorship);
            model.addAttribute("isOwner", true);
            return "sponsors/event-sponsorships";
        }
        sponsorService.addSponsorship(eventId, sponsorId, sponsorship);
        redirectAttributes.addFlashAttribute("successMessage", "Sponsorship added successfully.");
        return "redirect:/sponsors/event/" + eventId;
    }

    @PostMapping("/sponsorship/{id}/delete")
    public String deleteSponsorship(@PathVariable Long id, @RequestParam Long eventId,
                                     RedirectAttributes redirectAttributes, Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-009 fix
        sponsorService.deleteSponsorship(id);
        redirectAttributes.addFlashAttribute("successMessage", "Sponsorship removed.");
        return "redirect:/sponsors/event/" + eventId;
    }
}
