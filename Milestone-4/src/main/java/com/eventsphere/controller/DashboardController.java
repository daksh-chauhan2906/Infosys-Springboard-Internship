package com.eventsphere.controller;

import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Event;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.BudgetRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ExpenseRepository;
import com.eventsphere.repository.SponsorshipRepository;
import com.eventsphere.repository.VendorRepository;
import com.eventsphere.repository.VenueRepository;
import com.eventsphere.service.ResourceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final EventRepository eventRepository;
    private final AttendeeRepository attendeeRepository;
    private final VendorRepository vendorRepository;
    private final VenueRepository venueRepository;
    private final ResourceService resourceService;
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final SponsorshipRepository sponsorshipRepository;

    public DashboardController(EventRepository eventRepository,
                               AttendeeRepository attendeeRepository,
                               VendorRepository vendorRepository,
                               VenueRepository venueRepository,
                               ResourceService resourceService,
                               BudgetRepository budgetRepository,
                               ExpenseRepository expenseRepository,
                               SponsorshipRepository sponsorshipRepository) {
        this.eventRepository = eventRepository;
        this.attendeeRepository = attendeeRepository;
        this.vendorRepository = vendorRepository;
        this.venueRepository = venueRepository;
        this.resourceService = resourceService;
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.sponsorshipRepository = sponsorshipRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalEvents", eventRepository.count());
        model.addAttribute("totalAttendees", attendeeRepository.count());
        model.addAttribute("checkedInAttendees",
                attendeeRepository.countByAttendanceStatus(AttendanceStatus.CHECKED_IN));
        model.addAttribute("totalVendors", vendorRepository.count());
        model.addAttribute("totalVenues", venueRepository.count());
        model.addAttribute("totalResources", resourceService.findAll().size());

        BigDecimal totalBudget = budgetRepository.sumAllBudgets();
        BigDecimal totalExpenses = expenseRepository.sumAllAmounts();
        BigDecimal remainingBudget = totalBudget.subtract(totalExpenses);
        BigDecimal totalSponsorship = sponsorshipRepository.sumAllAmounts();

        model.addAttribute("totalBudget", totalBudget);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("remainingBudget", remainingBudget);
        model.addAttribute("totalSponsorship", totalSponsorship);

        List<Event> allUpcoming = eventRepository
                .findByStartDateTimeGreaterThanEqualOrderByStartDateTimeAsc(LocalDateTime.now());
        List<Event> upcomingEvents = allUpcoming.subList(0, Math.min(10, allUpcoming.size()));
        model.addAttribute("upcomingEvents", upcomingEvents);

        return "dashboard";
    }
}
