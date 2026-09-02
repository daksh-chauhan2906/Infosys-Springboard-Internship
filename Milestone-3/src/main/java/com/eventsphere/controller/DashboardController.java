package com.eventsphere.controller;

import com.eventsphere.model.Event;
import com.eventsphere.repository.AttendeeRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.service.EventService;
import com.eventsphere.service.ResourceService;
import com.eventsphere.service.VenueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    private final EventService eventService;
    private final VenueService venueService;
    private final ResourceService resourceService;
    private final EventRepository eventRepository;
    private final AttendeeRepository attendeeRepository;

    public DashboardController(EventService eventService,
                               VenueService venueService,
                               ResourceService resourceService,
                               EventRepository eventRepository,
                               AttendeeRepository attendeeRepository) {
        this.eventService = eventService;
        this.venueService = venueService;
        this.resourceService = resourceService;
        this.eventRepository = eventRepository;
        this.attendeeRepository = attendeeRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        int eventCount = eventService.findAll().size();
        int venueCount = venueService.findAll().size();
        int resourceCount = resourceService.findAll().size();
        long attendeeCount = attendeeRepository.count();

        List<Event> allUpcoming = eventRepository.findByDateGreaterThanEqualOrderByDateAsc(LocalDate.now());
        List<Event> upcomingEvents = allUpcoming.subList(0, Math.min(10, allUpcoming.size()));

        model.addAttribute("eventCount", eventCount);
        model.addAttribute("venueCount", venueCount);
        model.addAttribute("resourceCount", resourceCount);
        model.addAttribute("attendeeCount", attendeeCount);
        model.addAttribute("upcomingEvents", upcomingEvents);

        return "dashboard";
    }
}
