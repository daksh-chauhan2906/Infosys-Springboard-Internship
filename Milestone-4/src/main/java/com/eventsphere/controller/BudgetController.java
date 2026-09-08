package com.eventsphere.controller;

import com.eventsphere.model.Budget;
import com.eventsphere.service.BudgetService;
import com.eventsphere.service.EventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Optional;

@Controller
@RequestMapping("/budget")
public class BudgetController {

    private final BudgetService budgetService;
    private final EventService eventService;

    public BudgetController(BudgetService budgetService, EventService eventService) {
        this.budgetService = budgetService;
        this.eventService = eventService;
    }

    // BUG-014 fix: add isOwner flag — template will hide save form for non-owners
    @GetMapping("/event/{eventId}")
    public String viewBudget(@PathVariable Long eventId, Model model, Principal principal) {
        model.addAttribute("event", eventService.findById(eventId));
        Optional<Budget> budget = budgetService.findByEventId(eventId);
        model.addAttribute("budget", budget.orElse(null));
        model.addAttribute("totalExpenses", budgetService.getTotalExpenses(eventId));
        model.addAttribute("remainingBudget", budgetService.getRemainingBudget(eventId));
        model.addAttribute("utilization", budgetService.getBudgetUtilization(eventId));
        model.addAttribute("budgetExceeded", budgetService.isBudgetExceeded(eventId));
        Budget form = budget.orElse(new Budget());
        model.addAttribute("budgetForm", form);
        model.addAttribute("isOwner", eventService.isOwner(eventId, principal.getName())); // BUG-014 fix
        return "budget/view";
    }

    @PostMapping("/event/{eventId}")
    public String saveBudget(@PathVariable Long eventId,
                             @Valid Budget budgetForm,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Principal principal) {
        eventService.assertOwner(eventId, principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", eventService.findById(eventId));
            model.addAttribute("totalExpenses", budgetService.getTotalExpenses(eventId));
            model.addAttribute("remainingBudget", budgetService.getRemainingBudget(eventId));
            model.addAttribute("utilization", budgetService.getBudgetUtilization(eventId));
            model.addAttribute("budgetExceeded", budgetService.isBudgetExceeded(eventId));
            model.addAttribute("budgetForm", budgetForm);
            model.addAttribute("isOwner", true);
            return "budget/view";
        }
        budgetService.setOrUpdate(eventId, budgetForm.getTotalBudget());
        redirectAttributes.addFlashAttribute("successMessage", "Budget saved successfully.");
        return "redirect:/budget/event/" + eventId;
    }
}
