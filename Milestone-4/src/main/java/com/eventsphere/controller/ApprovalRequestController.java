package com.eventsphere.controller;

import com.eventsphere.model.ApprovalRequest;
import com.eventsphere.model.NotificationType;
import com.eventsphere.model.Organizer;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.service.ApprovalRequestService;
import com.eventsphere.service.EventService;
import com.eventsphere.service.NotificationService;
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
@RequestMapping("/approvals")
public class ApprovalRequestController {

    private final ApprovalRequestService approvalRequestService;
    private final EventService eventService;
    private final NotificationService notificationService;
    private final OrganizerRepository organizerRepository;

    public ApprovalRequestController(ApprovalRequestService approvalRequestService,
                                      EventService eventService,
                                      NotificationService notificationService,
                                      OrganizerRepository organizerRepository) {
        this.approvalRequestService = approvalRequestService;
        this.eventService = eventService;
        this.notificationService = notificationService;
        this.organizerRepository = organizerRepository;
    }

    @GetMapping
    public String listPending(Model model, Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        boolean isAdmin = org != null && "ROLE_ADMIN".equals(org.getRole());
        if (isAdmin) {
            model.addAttribute("pendingRequests", approvalRequestService.findPending());
            model.addAttribute("allRequests", approvalRequestService.findAll());
        } else {
            // Organizers only see approval requests for their own events
            model.addAttribute("pendingRequests", approvalRequestService.findPendingByOrganizer(principal.getName()));
            model.addAttribute("allRequests", approvalRequestService.findByOrganizer(principal.getName()));
        }
        model.addAttribute("isAdmin", isAdmin);
        return "approvals/list";
    }

    @GetMapping("/event/{eventId}/new")
    public String showNewForm(@PathVariable Long eventId, Model model, Principal principal) {
        eventService.assertOwner(eventId, principal.getName());
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("approvalRequest", new ApprovalRequest());
        return "approvals/form";
    }

    @PostMapping("/event/{eventId}")
    public String createRequest(@PathVariable Long eventId,
                                @Valid ApprovalRequest approvalRequest,
                                BindingResult bindingResult, Model model,
                                RedirectAttributes redirectAttributes,
                                Principal principal) {
        eventService.assertOwner(eventId, principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", eventService.findById(eventId));
            return "approvals/form";
        }
        ApprovalRequest saved = approvalRequestService.create(eventId, approvalRequest);
        // BUG-020 fix: notify actual user
        notificationService.create(
            "New approval request: " + saved.getRequestType() + " for event " + saved.getEvent().getName() + ".",
            NotificationType.APPROVAL, principal.getName()); // BUG-020 fix
        redirectAttributes.addFlashAttribute("successMessage", "Approval request submitted.");
        return "redirect:/approvals";
    }

    // BUG-013 fix: approve/reject restricted to ROLE_ADMIN
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes,
                          Principal principal) {
        requireAdmin(principal); // BUG-013 fix
        ApprovalRequest request = approvalRequestService.approve(id);
        notificationService.create(
            "Approval request '" + request.getRequestType() + "' for " +
            request.getEvent().getName() + " has been approved.",
            NotificationType.APPROVAL, request.getEvent().getOrganizer() != null
                ? request.getEvent().getOrganizer().getUsername() : principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Request approved.");
        return "redirect:/approvals";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes,
                         Principal principal) {
        requireAdmin(principal); // BUG-013 fix
        ApprovalRequest request = approvalRequestService.reject(id);
        notificationService.create(
            "Approval request '" + request.getRequestType() + "' for " +
            request.getEvent().getName() + " has been rejected.",
            NotificationType.APPROVAL, request.getEvent().getOrganizer() != null
                ? request.getEvent().getOrganizer().getUsername() : principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Request rejected.");
        return "redirect:/approvals";
    }

    private void requireAdmin(Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org == null || !"ROLE_ADMIN".equals(org.getRole())) {
            throw new AccessDeniedException("Only administrators can approve or reject requests.");
        }
    }
}
