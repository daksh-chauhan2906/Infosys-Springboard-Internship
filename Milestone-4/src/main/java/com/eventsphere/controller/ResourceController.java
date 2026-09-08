package com.eventsphere.controller;

import com.eventsphere.model.Organizer;
import com.eventsphere.model.Resource;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.service.ResourceService;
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
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final OrganizerRepository organizerRepository;

    public ResourceController(ResourceService resourceService, OrganizerRepository organizerRepository) {
        this.resourceService = resourceService;
        this.organizerRepository = organizerRepository;
    }

    private void requireAdmin(Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org == null || !"ROLE_ADMIN".equals(org.getRole())) {
            throw new AccessDeniedException("Only administrators can manage resources.");
        }
    }

    @GetMapping
    public String listResources(Model model, Principal principal) {
        model.addAttribute("resources", resourceService.findAll());
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        model.addAttribute("isAdmin", org != null && "ROLE_ADMIN".equals(org.getRole()));
        return "resources/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model, Principal principal) {
        requireAdmin(principal); // BUG-005 fix
        model.addAttribute("resource", new Resource());
        return "resources/form";
    }

    @PostMapping
    public String submitAddForm(@Valid Resource resource, BindingResult bindingResult,
                                RedirectAttributes redirectAttributes, Principal principal) {
        requireAdmin(principal); // BUG-005 fix
        if (bindingResult.hasErrors()) {
            return "resources/form";
        }
        resourceService.save(resource);
        redirectAttributes.addFlashAttribute("successMessage", "Resource created successfully.");
        return "redirect:/resources";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        requireAdmin(principal); // BUG-005 fix
        model.addAttribute("resource", resourceService.findById(id));
        return "resources/form";
    }

    @PostMapping("/{id}")
    public String submitEditForm(@PathVariable Long id, @Valid Resource resource,
                                 BindingResult bindingResult, Model model,
                                 RedirectAttributes redirectAttributes, Principal principal) {
        requireAdmin(principal); // BUG-005 fix
        if (bindingResult.hasErrors()) {
            return "resources/form";
        }
        try {
            resourceService.update(id, resource);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("resource", resource);
            return "resources/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Resource updated successfully.");
        return "redirect:/resources";
    }

    @PostMapping("/{id}/delete")
    public String deleteResource(@PathVariable Long id, RedirectAttributes redirectAttributes,
                                 Principal principal) {
        requireAdmin(principal); // BUG-005 fix
        resourceService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Resource deleted successfully.");
        return "redirect:/resources";
    }
}
