package com.eventsphere.controller;

import com.eventsphere.model.Resource;
import com.eventsphere.service.ResourceService;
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
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    // GET /resources — list all resources
    @GetMapping
    public String listResources(Model model) {
        model.addAttribute("resources", resourceService.findAll());
        return "resources/list";
    }

    // GET /resources/new — show empty add form
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("resource", new Resource());
        return "resources/form";
    }

    // POST /resources — submit add form
    @PostMapping
    public String submitAddForm(@Valid Resource resource,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "resources/form";
        }
        resourceService.save(resource);
        redirectAttributes.addFlashAttribute("successMessage", "Resource created successfully.");
        return "redirect:/resources";
    }

    // GET /resources/{id}/edit — show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("resource", resourceService.findById(id));
        return "resources/form";
    }

    // POST /resources/{id} — submit edit form
    @PostMapping("/{id}")
    public String submitEditForm(@PathVariable Long id,
                                 @Valid Resource resource,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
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

    // POST /resources/{id}/delete — delete a resource
    @PostMapping("/{id}/delete")
    public String deleteResource(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        resourceService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Resource deleted successfully.");
        return "redirect:/resources";
    }
}
