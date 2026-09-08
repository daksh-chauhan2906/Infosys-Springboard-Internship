package com.eventsphere.controller;

import com.eventsphere.model.Notification;
import com.eventsphere.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // BUG-012 fix: filter notifications to current user's username
    @GetMapping
    public String listNotifications(Model model, Principal principal) {
        List<Notification> all = notificationService.findAll();
        List<Notification> myNotifications = new ArrayList<>();
        for (Notification n : all) {
            // Show if recipient matches current user OR recipient is "organizer" (legacy/broadcast)
            if (n.getRecipient() == null
                    || n.getRecipient().equals(principal.getName())
                    || n.getRecipient().equals("organizer")) {
                myNotifications.add(n);
            }
        }
        long unread = 0;
        for (Notification n : myNotifications) {
            if (!n.isReadStatus()) unread++;
        }
        model.addAttribute("notifications", myNotifications);
        model.addAttribute("unreadCount", unread);
        return "notifications/list";
    }

    @PostMapping("/{id}/read")
    public String markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/notifications";
    }

    @PostMapping("/read-all")
    public String markAllRead(RedirectAttributes redirectAttributes) {
        notificationService.markAllAsRead();
        redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read.");
        return "redirect:/notifications";
    }
}
