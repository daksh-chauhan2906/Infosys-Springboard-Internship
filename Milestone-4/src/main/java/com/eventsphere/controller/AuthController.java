package com.eventsphere.controller;

import com.eventsphere.model.Organizer;
import com.eventsphere.service.OrganizerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final OrganizerService organizerService;

    public AuthController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("organizer", new Organizer());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String submitSignup(@Valid @ModelAttribute("organizer") Organizer organizer,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }
        try {
            organizerService.register(organizer);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully. You can now log in.");
            return "redirect:/login";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/signup";
        }
    }
}
