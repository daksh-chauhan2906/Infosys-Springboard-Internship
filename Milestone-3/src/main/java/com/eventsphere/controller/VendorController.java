package com.eventsphere.controller;

import com.eventsphere.model.Vendor;
import com.eventsphere.service.EventService;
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

@Controller
@RequestMapping("/vendors")
public class VendorController {

    private final VendorService vendorService;
    private final EventService eventService;

    public VendorController(VendorService vendorService, EventService eventService) {
        this.vendorService = vendorService;
        this.eventService = eventService;
    }

    // GET /vendors — list all vendors with optional search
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

    // GET /vendors/new — show add form
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("vendor", new Vendor());
        return "vendors/form";
    }

    // POST /vendors — submit add form
    @PostMapping
    public String submitAdd(@Valid Vendor vendor, BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "vendors/form";
        }
        vendorService.save(vendor);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor added successfully.");
        return "redirect:/vendors";
    }

    // GET /vendors/{id}/edit — show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("vendor", vendorService.findById(id));
        return "vendors/form";
    }

    // POST /vendors/{id} — submit edit form
    @PostMapping("/{id}")
    public String submitEdit(@PathVariable Long id, @Valid Vendor vendor,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "vendors/form";
        }
        vendorService.update(id, vendor);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor updated successfully.");
        return "redirect:/vendors";
    }

    // POST /vendors/{id}/delete — delete vendor
    @PostMapping("/{id}/delete")
    public String deleteVendor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vendorService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor deleted successfully.");
        return "redirect:/vendors";
    }

    // GET /vendors/assign — show assign-vendor-to-event form
    @GetMapping("/assign")
    public String showAssignForm(Model model) {
        model.addAttribute("events", eventService.findAll());
        model.addAttribute("vendors", vendorService.findAll());
        return "vendors/assign";
    }

    // POST /vendors/assign — submit vendor assignment
    @PostMapping("/assign")
    public String submitAssign(@RequestParam Long eventId, @RequestParam Long vendorId,
                               RedirectAttributes redirectAttributes, Model model) {
        try {
            vendorService.assignVendor(eventId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Vendor assigned successfully.");
            return "redirect:/vendors/event/" + eventId;
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("events", eventService.findAll());
            model.addAttribute("vendors", vendorService.findAll());
            return "vendors/assign";
        }
    }

    // GET /vendors/event/{eventId} — view vendors assigned to an event
    @GetMapping("/event/{eventId}")
    public String viewEventVendors(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("assignments", vendorService.findAssignmentsByEventId(eventId));
        model.addAttribute("allVendors", vendorService.findAll());
        return "vendors/event-vendors";
    }

    // POST /vendors/assignment/{assignmentId}/remove — remove a vendor assignment
    @PostMapping("/assignment/{assignmentId}/remove")
    public String removeAssignment(@PathVariable Long assignmentId,
                                   @RequestParam Long eventId,
                                   RedirectAttributes redirectAttributes) {
        vendorService.removeAssignment(assignmentId);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor assignment removed.");
        return "redirect:/vendors/event/" + eventId;
    }
}
