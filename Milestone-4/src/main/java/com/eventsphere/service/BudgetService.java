package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Budget;
import com.eventsphere.model.Event;
import com.eventsphere.repository.BudgetRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final EventRepository eventRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         EventRepository eventRepository,
                         ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.eventRepository = eventRepository;
        this.expenseRepository = expenseRepository;
    }

    public Optional<Budget> findByEventId(Long eventId) {
        return budgetRepository.findByEventId(eventId);
    }

    @Transactional
    public Budget setOrUpdate(Long eventId, BigDecimal totalBudget) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        Budget budget = budgetRepository.findByEventId(eventId).orElse(new Budget());
        budget.setEvent(event);
        budget.setTotalBudget(totalBudget);
        return budgetRepository.save(budget);
    }

    public BigDecimal getTotalExpenses(Long eventId) {
        return expenseRepository.sumAmountByEventId(eventId);
    }

    public BigDecimal getRemainingBudget(Long eventId) {
        Optional<Budget> budgetOpt = budgetRepository.findByEventId(eventId);
        if (budgetOpt.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalBudget = budgetOpt.get().getTotalBudget();
        BigDecimal totalExpenses = expenseRepository.sumAmountByEventId(eventId);
        return totalBudget.subtract(totalExpenses);
    }

    public BigDecimal getBudgetUtilization(Long eventId) {
        Optional<Budget> budgetOpt = budgetRepository.findByEventId(eventId);
        if (budgetOpt.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalBudget = budgetOpt.get().getTotalBudget();
        if (totalBudget.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalExpenses = expenseRepository.sumAmountByEventId(eventId);
        return totalExpenses.divide(totalBudget, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isBudgetExceeded(Long eventId) {
        return getRemainingBudget(eventId).compareTo(BigDecimal.ZERO) < 0;
    }
}
