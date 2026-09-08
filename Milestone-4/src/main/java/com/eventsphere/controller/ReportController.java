package com.eventsphere.controller;

import com.eventsphere.model.AttendanceStatus;
import com.eventsphere.model.Attendee;
import com.eventsphere.model.Budget;
import com.eventsphere.model.Event;
import com.eventsphere.model.Organizer;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.OrganizerRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.service.BudgetService;
import com.eventsphere.service.EventService;
import com.eventsphere.service.SponsorService;
import com.eventsphere.service.VendorService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final EventService eventService;
    private final AttendeeRepository attendeeRepository;
    private final BudgetService budgetService;
    private final SponsorService sponsorService;
    private final VendorService vendorService;
    private final ResourceAllocationRepository resourceAllocationRepository;
    private final OrganizerRepository organizerRepository;

    public ReportController(EventService eventService,
                             AttendeeRepository attendeeRepository,
                             BudgetService budgetService,
                             SponsorService sponsorService,
                             VendorService vendorService,
                             ResourceAllocationRepository resourceAllocationRepository,
                             OrganizerRepository organizerRepository) {
        this.eventService = eventService;
        this.attendeeRepository = attendeeRepository;
        this.budgetService = budgetService;
        this.sponsorService = sponsorService;
        this.vendorService = vendorService;
        this.resourceAllocationRepository = resourceAllocationRepository;
        this.organizerRepository = organizerRepository;
    }

    // BUG-017 fix: scope events to current organizer (admin sees all)
    private List<Event> getEventsForCurrentUser(Principal principal) {
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org != null && "ROLE_ADMIN".equals(org.getRole())) {
            return eventService.findAll();
        }
        return eventService.findByOrganizer(principal.getName());
    }

    @GetMapping("/events")
    public String eventReport(Model model, Principal principal) {
        List<EventReportRow> rows = buildEventRows(getEventsForCurrentUser(principal));
        model.addAttribute("rows", rows);
        return "reports/events";
    }

    @GetMapping("/events/{id}/pdf")
    public String pdfReport(@PathVariable Long id, Model model) {
        Event event = eventService.findById(id);
        List<EventReportRow> rows = buildEventRows(List.of(event));
        model.addAttribute("row", rows.get(0));
        model.addAttribute("event", event);
        model.addAttribute("attendees", attendeeRepository.findByEventIdOrderByNameAsc(id));
        model.addAttribute("vendorAssignments", vendorService.findAssignmentsByEventId(id));
        model.addAttribute("allocations", resourceAllocationRepository.findByEventId(id));
        return "reports/pdf";
    }

    @GetMapping("/csv/events")
    public void csvEvents(HttpServletResponse response, Principal principal) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"event-report.csv\"");
        List<EventReportRow> rows = buildEventRows(getEventsForCurrentUser(principal));
        PrintWriter writer = response.getWriter();
        writer.println("Event ID,Name,Start,End,Venue,Status,Registrations,Checked In,Attendance Rate,Resources,Vendors,Budget,Expenses,Remaining,Sponsorship");
        for (EventReportRow r : rows) {
            writer.printf("%d,\"%s\",%s,%s,\"%s\",%s,%d,%d,%s%%,%d,%d,%s,%s,%s,%s%n",
                r.getId(), r.getName(), r.getStartDate(), r.getEndDate(),
                r.getVenueName(), r.getStatus(),
                r.getRegistrations(), r.getCheckedIn(), r.getAttendanceRate(),
                r.getResourceCount(), r.getVendorCount(),
                r.getBudget(), r.getExpenses(), r.getRemainingBudget(), r.getSponsorshipRevenue());
        }
        writer.flush();
    }

    @GetMapping("/csv/attendees")
    public void csvAttendees(HttpServletResponse response, Principal principal) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"attendee-report.csv\"");
        // BUG-017 fix: scope attendees to organizer's events
        List<Attendee> all;
        Organizer org = organizerRepository.findByUsername(principal.getName()).orElse(null);
        if (org != null && "ROLE_ADMIN".equals(org.getRole())) {
            all = attendeeRepository.findAll();
        } else {
            all = attendeeRepository.findByEventOrganizerUsername(principal.getName());
        }
        PrintWriter writer = response.getWriter();
        writer.println("Registration ID,Name,Email,Phone,Event,Ticket ID,Status");
        for (Attendee a : all) {
            String eventName = (a.getEvent() != null) ? a.getEvent().getName() : "";
            String status = (a.getAttendanceStatus() != null) ? a.getAttendanceStatus().name() : "";
            writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s%n",
                a.getRegistrationId(), a.getName(), a.getEmail(),
                a.getPhone() != null ? a.getPhone() : "",
                eventName, a.getTicketId(), status);
        }
        writer.flush();
    }

    @GetMapping("/csv/financial")
    public void csvFinancial(HttpServletResponse response, Principal principal) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"financial-report.csv\"");
        List<EventReportRow> rows = buildEventRows(getEventsForCurrentUser(principal));
        PrintWriter writer = response.getWriter();
        writer.println("Event ID,Name,Budget,Expenses,Remaining,Sponsorship");
        for (EventReportRow r : rows) {
            writer.printf("%d,\"%s\",%s,%s,%s,%s%n",
                r.getId(), r.getName(),
                r.getBudget(), r.getExpenses(), r.getRemainingBudget(), r.getSponsorshipRevenue());
        }
        writer.flush();
    }

    private List<EventReportRow> buildEventRows(List<Event> events) {
        List<EventReportRow> rows = new ArrayList<>();
        for (Event e : events) {
            long registrations = attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.REGISTERED)
                               + attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.CHECKED_IN);
            long checkedIn = attendeeRepository.countByEventIdAndAttendanceStatus(e.getId(), AttendanceStatus.CHECKED_IN);
            String attendanceRate = "0.00";
            if (registrations > 0) {
                attendanceRate = BigDecimal.valueOf(checkedIn)
                        .divide(BigDecimal.valueOf(registrations), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP).toPlainString();
            }
            int resourceCount = resourceAllocationRepository.findByEventId(e.getId()).size();
            int vendorCount = vendorService.findAssignmentsByEventId(e.getId()).size();
            Optional<Budget> budgetOpt = budgetService.findByEventId(e.getId());
            String budget = budgetOpt.map(b -> b.getTotalBudget().toPlainString()).orElse("0.00");
            String expenses = budgetService.getTotalExpenses(e.getId()).toPlainString();
            String remaining = budgetService.getRemainingBudget(e.getId()).toPlainString();
            String sponsorship = sponsorService.getTotalSponsorshipAmount(e.getId()).toPlainString();
            String venueName = (e.getVenue() != null) ? e.getVenue().getName() : "Not assigned";
            String statusName = (e.getStatus() != null) ? e.getStatus().name() : "";
            String startDate = (e.getStartDateTime() != null) ? e.getStartDateTime().toString() : "";
            String endDate = (e.getEndDateTime() != null) ? e.getEndDateTime().toString() : "";
            rows.add(new EventReportRow(e.getId(), e.getName(), startDate, endDate,
                venueName, statusName, registrations, checkedIn, attendanceRate,
                resourceCount, vendorCount, budget, expenses, remaining, sponsorship));
        }
        return rows;
    }

    public static class EventReportRow {
        private Long id; private String name; private String startDate; private String endDate;
        private String venueName; private String status; private long registrations;
        private long checkedIn; private String attendanceRate; private int resourceCount;
        private int vendorCount; private String budget; private String expenses;
        private String remainingBudget; private String sponsorshipRevenue;

        public EventReportRow(Long id, String name, String startDate, String endDate,
                               String venueName, String status, long registrations, long checkedIn,
                               String attendanceRate, int resourceCount, int vendorCount,
                               String budget, String expenses, String remainingBudget, String sponsorshipRevenue) {
            this.id=id; this.name=name; this.startDate=startDate; this.endDate=endDate;
            this.venueName=venueName; this.status=status; this.registrations=registrations;
            this.checkedIn=checkedIn; this.attendanceRate=attendanceRate;
            this.resourceCount=resourceCount; this.vendorCount=vendorCount;
            this.budget=budget; this.expenses=expenses;
            this.remainingBudget=remainingBudget; this.sponsorshipRevenue=sponsorshipRevenue;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
        public String getVenueName() { return venueName; }
        public String getStatus() { return status; }
        public long getRegistrations() { return registrations; }
        public long getCheckedIn() { return checkedIn; }
        public String getAttendanceRate() { return attendanceRate; }
        public int getResourceCount() { return resourceCount; }
        public int getVendorCount() { return vendorCount; }
        public String getBudget() { return budget; }
        public String getExpenses() { return expenses; }
        public String getRemainingBudget() { return remainingBudget; }
        public String getSponsorshipRevenue() { return sponsorshipRevenue; }
    }
}
