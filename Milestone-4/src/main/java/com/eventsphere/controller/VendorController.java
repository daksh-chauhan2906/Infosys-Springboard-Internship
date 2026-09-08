package com.eventsphere.controller;

import com.eventsphere.model.NotificationType;
import com.eventsphere.model.Vendor;
import com.eventsphere.service.EventService;
import com.eventsphere.service.NotificationService;
import com.eventsphere.service.VendorService;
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
@RequestMapping("/vendors")
public class VendorController {

    private final VendorService vendorService;
    private final EventService eventService;
    private final NotificationService notificationService;

    public VendorController(VendorService vendorService, EventService eventService,
                             NotificationService notificationService) {
        this.vendorService = vendorService;
        this.eventService = eventService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String listVendors(@RequestParam(required = false) String search, Model model) {
        if (search != null && !search.trim().isEmpty()) {
            model.addAttribute("vendors", vendorService.search(search));
        } else {
            model.addAttribute("vendors", vendorService.findAll());
        }
        model.addAttribute("search", search);
        return "vendors/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("vendor", new Vendor());
        return "vendors/form";
    }

    @PostMapping
    public String submitAdd(@Valid Vendor vendor, BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "vendors/form";
        vendorService.save(vendor);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor added successfully.");
        return "redirect:/vendors";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("vendor", vendorService.findById(id));
        return "vendors/form";
    }

    @PostMapping("/{id}")
    public String submitEdit(@PathVariable Long id, @Valid Vendor vendor,
                             BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "vendors/form";
        vendorService.update(id, vendor);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor updated successfully.");
        return "redirect:/vendors";
    }

    @PostMapping("/{id}/delete")
    public String deleteVendor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vendorService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor deleted successfully.");
        return "redirect:/vendors";
    }

    // BUG-007 fix: show only current organizer's events in dropdown
    @GetMapping("/assign")
    public String showAssignForm(Model model, Principal principal) {
        model.addAttribute("events", eventService.findByOrganizer(principal.getName())); // BUG-007 fix
        model.addAttribute("vendors", vendorService.findAll());
        return "vendors/assign";
    }

    // BUG-008 fix: assertOwner before assigning vendor
    // BUG-020 fix: use principal.getName() as notification recipient
    @PostMapping("/assign")
    public String submitAssign(@RequestParam Long eventId, @RequestParam Long vendorId,
                               RedirectAttributes redirectAttributes, Model model,
                               Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-008 fix
        try {
            vendorService.assignVendor(eventId, vendorId);
            // BUG-020 fix: notify the actual user performing the action
            String eventName = eventService.findById(eventId).getName();
            String vendorName = vendorService.findById(vendorId).getName();
            notificationService.create(
                "Vendor '" + vendorName + "' assigned to event '" + eventName + "'.",
                NotificationType.VENDOR_ASSIGNMENT, principal.getName()); // BUG-020 fix
            redirectAttributes.addFlashAttribute("successMessage", "Vendor assigned successfully.");
            return "redirect:/vendors/event/" + eventId;
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("events", eventService.findByOrganizer(principal.getName()));
            model.addAttribute("vendors", vendorService.findAll());
            return "vendors/assign";
        }
    }

    @GetMapping("/event/{eventId}")
    public String viewEventVendors(@PathVariable Long eventId, Model model, Principal principal) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("assignments", vendorService.findAssignmentsByEventId(eventId));
        model.addAttribute("allVendors", vendorService.findAll());
        model.addAttribute("isOwner", eventService.isOwner(eventId, principal.getName()));
        return "vendors/event-vendors";
    }

    // BUG-008 fix: assertOwner before removing vendor assignment
    @PostMapping("/assignment/{assignmentId}/remove")
    public String removeAssignment(@PathVariable Long assignmentId,
                                   @RequestParam Long eventId,
                                   RedirectAttributes redirectAttributes,
                                   Principal principal) {
        eventService.assertOwner(eventId, principal.getName()); // BUG-008 fix
        vendorService.removeAssignment(assignmentId);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor assignment removed.");
        return "redirect:/vendors/event/" + eventId;
    }
}
