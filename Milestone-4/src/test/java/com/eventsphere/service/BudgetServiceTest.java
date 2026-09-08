package com.eventsphere.service;

import com.eventsphere.model.Budget;
import com.eventsphere.model.Event;
import com.eventsphere.repository.BudgetRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    void getRemainingBudget_returnsCorrectValue() {
        Budget budget = new Budget();
        budget.setTotalBudget(new BigDecimal("5000.00"));

        when(budgetRepository.findByEventId(1L)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByEventId(1L)).thenReturn(new BigDecimal("1500.00"));

        BigDecimal remaining = budgetService.getRemainingBudget(1L);
        assertEquals(new BigDecimal("3500.00"), remaining);
    }

    @Test
    void getRemainingBudget_whenNoBudget_returnsZero() {
        when(budgetRepository.findByEventId(1L)).thenReturn(Optional.empty());

        BigDecimal remaining = budgetService.getRemainingBudget(1L);
        assertEquals(BigDecimal.ZERO, remaining);
    }

    @Test
    void getBudgetUtilization_calculatesCorrectly() {
        Budget budget = new Budget();
        budget.setTotalBudget(new BigDecimal("10000.00"));

        when(budgetRepository.findByEventId(1L)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByEventId(1L)).thenReturn(new BigDecimal("2500.00"));

        BigDecimal utilization = budgetService.getBudgetUtilization(1L);
        assertEquals(new BigDecimal("25.00"), utilization);
    }

    @Test
    void isBudgetExceeded_whenOverBudget_returnsTrue() {
        Budget budget = new Budget();
        budget.setTotalBudget(new BigDecimal("1000.00"));

        when(budgetRepository.findByEventId(1L)).thenReturn(Optional.of(budget));
        when(expenseRepository.sumAmountByEventId(1L)).thenReturn(new BigDecimal("1500.00"));

        assertEquals(true, budgetService.isBudgetExceeded(1L));
    }
}
