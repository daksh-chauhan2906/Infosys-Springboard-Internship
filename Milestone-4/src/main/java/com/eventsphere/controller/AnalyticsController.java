package com.eventsphere.controller;

import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Event;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.BudgetRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.ResourceRepository;
import com.eventsphere.repository.VendorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final EventRepository eventRepository;
    private final AttendeeRepository attendeeRepository;
    private final VendorRepository vendorRepository;
    private final ResourceRepository resourceRepository;
    private final ResourceAllocationRepository resourceAllocationRepository;
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;

    public AnalyticsController(EventRepository eventRepository,
                                AttendeeRepository attendeeRepository,
                                VendorRepository vendorRepository,
                                ResourceRepository resourceRepository,
                                ResourceAllocationRepository resourceAllocationRepository,
                                BudgetRepository budgetRepository,
                                ExpenseRepository expenseRepository) {
        this.eventRepository = eventRepository;
        this.attendeeRepository = attendeeRepository;
        this.vendorRepository = vendorRepository;
        this.resourceRepository = resourceRepository;
        this.resourceAllocationRepository = resourceAllocationRepository;
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
    }

    @GetMapping
    public String analytics(Model model) {
        // Attendance
        long totalEvents = eventRepository.count();
        long totalRegistrations = attendeeRepository.count();
        long checkedIn = attendeeRepository.countByAttendanceStatus(AttendanceStatus.CHECKED_IN);

        BigDecimal attendanceRate = BigDecimal.ZERO;
        if (totalRegistrations > 0) {
            attendanceRate = BigDecimal.valueOf(checkedIn)
                    .divide(BigDecimal.valueOf(totalRegistrations), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("totalRegistrations", totalRegistrations);
        model.addAttribute("checkedIn", checkedIn);
        model.addAttribute("attendanceRate", attendanceRate);

        // Budget
        BigDecimal totalBudget = budgetRepository.sumAllBudgets();
        BigDecimal totalExpenses = expenseRepository.sumAllAmounts();
        BigDecimal remainingBudget = totalBudget.subtract(totalExpenses);

        BigDecimal budgetUtilization = BigDecimal.ZERO;
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            budgetUtilization = totalExpenses
                    .divide(totalBudget, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        model.addAttribute("totalBudget", totalBudget);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("remainingBudget", remainingBudget);
        model.addAttribute("budgetUtilization", budgetUtilization);

        model.addAttribute("totalVendors", vendorRepository.count());

        // Resource utilization
        long totalQuantityAll = 0;
        long allocatedAll = 0;
        List<com.eventsphere.model.Resource> resources = resourceRepository.findAll();
        for (com.eventsphere.model.Resource r : resources) {
            totalQuantityAll += r.getTotalQuantity();
            allocatedAll += resourceAllocationRepository.sumAllocatedQuantityByResourceId(r.getId());
        }
        BigDecimal resourceUtilization = BigDecimal.ZERO;
        if (totalQuantityAll > 0) {
            resourceUtilization = BigDecimal.valueOf(allocatedAll)
                    .divide(BigDecimal.valueOf(totalQuantityAll), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        model.addAttribute("totalQuantityAll", totalQuantityAll);
        model.addAttribute("allocatedAll", allocatedAll);
        model.addAttribute("resourceUtilization", resourceUtilization);

        List<ResourceUtilizationRow> resourceRows = new ArrayList<>();
        for (com.eventsphere.model.Resource r : resources) {
            int allocated = resourceAllocationRepository.sumAllocatedQuantityByResourceId(r.getId());
            int available = r.getAvailableQuantity();
            BigDecimal pct = BigDecimal.ZERO;
            if (r.getTotalQuantity() > 0) {
                pct = BigDecimal.valueOf(allocated)
                        .divide(BigDecimal.valueOf(r.getTotalQuantity()), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
            }
            resourceRows.add(new ResourceUtilizationRow(
                    r.getName(), r.getTotalQuantity(), allocated, available, pct));
        }
        model.addAttribute("resourceRows", resourceRows);

        // Chart data
        List<Event> events = eventRepository.findAllByOrderByStartDateTimeAsc();
        List<String> eventNames = new ArrayList<>();
        List<Long> registrationCounts = new ArrayList<>();
        List<Long> checkedInCounts = new ArrayList<>();

        for (Event e : events) {
            eventNames.add(e.getName().replace("'", "\\'"));
            long reg = attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.REGISTERED)
                     + attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.CHECKED_IN);
            long ci = attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.CHECKED_IN);
            registrationCounts.add(reg);
            checkedInCounts.add(ci);
        }
        model.addAttribute("chartEventNames", eventNames);
        model.addAttribute("chartRegistrations", registrationCounts);
        model.addAttribute("chartCheckedIn", checkedInCounts);
        model.addAttribute("chartNotCheckedIn", totalRegistrations - checkedIn);
        model.addAttribute("totalBudgetDouble", totalBudget.doubleValue());
        model.addAttribute("totalExpensesDouble", totalExpenses.doubleValue());

        long forecast = totalEvents > 0 ? totalRegistrations / totalEvents : 0;
        model.addAttribute("forecastAttendance", forecast);

        return "analytics/index";
    }

    public static class ResourceUtilizationRow {
        private final String name;
        private final int totalQuantity;
        private final int allocatedQuantity;
        private final int availableQuantity;
        private final BigDecimal utilizationPercent;

        public ResourceUtilizationRow(String name, int totalQuantity, int allocatedQuantity,
                                       int availableQuantity, BigDecimal utilizationPercent) {
            this.name = name;
            this.totalQuantity = totalQuantity;
            this.allocatedQuantity = allocatedQuantity;
            this.availableQuantity = availableQuantity;
            this.utilizationPercent = utilizationPercent;
        }

        public String getName() { return name; }
        public int getTotalQuantity() { return totalQuantity; }
        public int getAllocatedQuantity() { return allocatedQuantity; }
        public int getAvailableQuantity() { return availableQuantity; }
        public BigDecimal getUtilizationPercent() { return utilizationPercent; }
    }
}
