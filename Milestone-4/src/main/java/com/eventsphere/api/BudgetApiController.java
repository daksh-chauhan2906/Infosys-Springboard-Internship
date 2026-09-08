package com.eventsphere.api;

import com.eventsphere.model.Budget;
import com.eventsphere.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/budgets")
public class BudgetApiController {

    private final BudgetService budgetService;

    public BudgetApiController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<Map<String, Object>> getBudget(@PathVariable Long eventId) {
        Optional<Budget> budgetOpt = budgetService.findByEventId(eventId);
        BigDecimal totalBudget = budgetOpt.map(Budget::getTotalBudget).orElse(BigDecimal.ZERO);
        BigDecimal totalExpenses = budgetService.getTotalExpenses(eventId);
        BigDecimal remaining = budgetService.getRemainingBudget(eventId);
        BigDecimal utilization = budgetService.getBudgetUtilization(eventId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("eventId", eventId);
        result.put("totalBudget", totalBudget);
        result.put("totalExpenses", totalExpenses);
        result.put("remainingBudget", remaining);
        result.put("utilizationPercent", utilization);
        result.put("budgetExceeded", budgetService.isBudgetExceeded(eventId));

        return ResponseEntity.ok(result);
    }
}
