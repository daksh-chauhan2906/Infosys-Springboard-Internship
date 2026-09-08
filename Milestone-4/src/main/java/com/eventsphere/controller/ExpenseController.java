package com.eventsphere.controller;

import com.eventsphere.model.Expense;
import com.eventsphere.model.ExpenseCategory;
import com.eventsphere.model.NotificationType;
import com.eventsphere.service.BudgetService;
import com.eventsphere.service.EventService;
import com.eventsphere.service.ExpenseService;
import com.eventsphere.service.NotificationService;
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

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final EventService eventService;
    private final BudgetService budgetService;
    private final NotificationService notificationService;

    public ExpenseController(ExpenseService expenseService, EventService eventService,
                             BudgetService budgetService, NotificationService notificationService) {
        this.expenseService = expenseService;
        this.eventService = eventService;
        this.budgetService = budgetService;
        this.notificationService = notificationService;
    }

    // Read: open to all organizers
    @GetMapping("/event/{eventId}")
    public String listExpenses(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("expenses", expenseService.findByEventId(eventId));
        model.addAttribute("totalExpenses", budgetService.getTotalExpenses(eventId));
        model.addAttribute("remainingBudget", budgetService.getRemainingBudget(eventId));
        model.addAttribute("budgetExceeded", budgetService.isBudgetExceeded(eventId));
        return "expenses/list";
    }

    // Write: ownership enforced
    @GetMapping("/event/{eventId}/new")
    public String showAddForm(@PathVariable Long eventId, Model model, Principal principal) {
        eventService.assertOwner(eventId, principal.getName());
        model.addAttribute("event", eventService.findById(eventId));
        model.addAttribute("expense", new Expense());
        model.addAttribute("categories", ExpenseCategory.values());
        return "expenses/form";
    }

    @PostMapping("/event/{eventId}")
    public String addExpense(@PathVariable Long eventId, @Valid Expense expense,
                             BindingResult bindingResult, Model model,
                             RedirectAttributes redirectAttributes, Principal principal) {
        eventService.assertOwner(eventId, principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", eventService.findById(eventId));
            model.addAttribute("categories", ExpenseCategory.values());
            return "expenses/form";
        }
        expenseService.save(eventId, expense);
        if (budgetService.isBudgetExceeded(eventId)) {
            String eventName = eventService.findById(eventId).getName();
            notificationService.create(
                "Budget exceeded for event: " + eventName + ". Total expenses surpass the budget.",
                NotificationType.GENERAL, "organizer");
        }
        redirectAttributes.addFlashAttribute("successMessage", "Expense added successfully.");
        return "redirect:/expenses/event/" + eventId;
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        Expense expense = expenseService.findById(id);
        eventService.assertOwner(expense.getEvent().getId(), principal.getName());
        model.addAttribute("expense", expense);
        model.addAttribute("event", expense.getEvent());
        model.addAttribute("categories", ExpenseCategory.values());
        return "expenses/form";
    }

    @PostMapping("/{id}")
    public String updateExpense(@PathVariable Long id, @Valid Expense expense,
                                BindingResult bindingResult, Model model,
                                RedirectAttributes redirectAttributes, Principal principal) {
        Expense existing = expenseService.findById(id);
        eventService.assertOwner(existing.getEvent().getId(), principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", existing.getEvent());
            model.addAttribute("categories", ExpenseCategory.values());
            return "expenses/form";
        }
        expenseService.update(id, expense);
        redirectAttributes.addFlashAttribute("successMessage", "Expense updated successfully.");
        return "redirect:/expenses/event/" + existing.getEvent().getId();
    }

    @PostMapping("/{id}/delete")
    public String deleteExpense(@PathVariable Long id, RedirectAttributes redirectAttributes,
                                Principal principal) {
        Expense expense = expenseService.findById(id);
        Long eventId = expense.getEvent().getId();
        eventService.assertOwner(eventId, principal.getName());
        expenseService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Expense deleted successfully.");
        return "redirect:/expenses/event/" + eventId;
    }
}
