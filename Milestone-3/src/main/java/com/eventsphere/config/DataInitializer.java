package com.eventsphere.config;

import com.eventsphere.model.Event;
import com.eventsphere.model.EventStatus;
import com.eventsphere.model.Resource;
import com.eventsphere.model.Venue;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ResourceRepository;
import com.eventsphere.repository.VenueRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements ApplicationRunner {

    private final VenueRepository venueRepository;
    private final ResourceRepository resourceRepository;
    private final EventRepository eventRepository;

    public DataInitializer(VenueRepository venueRepository,
                           ResourceRepository resourceRepository,
                           EventRepository eventRepository) {
        this.venueRepository = venueRepository;
        this.resourceRepository = resourceRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (venueRepository.count() == 0) {
            Venue mainAuditorium = new Venue();
            mainAuditorium.setName("Main Auditorium");
            mainAuditorium.setLocation("Building A, Ground Floor");
            mainAuditorium.setCapacity(500);
            venueRepository.save(mainAuditorium);

            Venue seminarHall = new Venue();
            seminarHall.setName("Seminar Hall");
            seminarHall.setLocation("Building B, First Floor");
            seminarHall.setCapacity(100);
            venueRepository.save(seminarHall);
        }

        if (resourceRepository.count() == 0) {
            Resource chairs = new Resource();
            chairs.setName("Chairs");
            chairs.setTotalQuantity(100);
            chairs.setAvailableQuantity(100);
            resourceRepository.save(chairs);

            Resource projectors = new Resource();
            projectors.setName("Projectors");
            projectors.setTotalQuantity(10);
            projectors.setAvailableQuantity(10);
            resourceRepository.save(projectors);

            Resource microphones = new Resource();
            microphones.setName("Microphones");
            microphones.setTotalQuantity(20);
            microphones.setAvailableQuantity(20);
            resourceRepository.save(microphones);
        }

        if (eventRepository.count() == 0) {
            Event aiWorkshop = new Event();
            aiWorkshop.setName("AI Workshop");
            aiWorkshop.setDate(LocalDate.now().plusMonths(1));
            aiWorkshop.setTime(LocalTime.of(10, 0));
            aiWorkshop.setDescription("An introductory workshop on Artificial Intelligence concepts.");
            aiWorkshop.setStatus(EventStatus.PLANNING);
            eventRepository.save(aiWorkshop);

            Event pythonBootcamp = new Event();
            pythonBootcamp.setName("Python Bootcamp");
            pythonBootcamp.setDate(LocalDate.now().plusMonths(2));
            pythonBootcamp.setTime(LocalTime.of(9, 0));
            pythonBootcamp.setDescription("A hands-on bootcamp for learning Python programming.");
            pythonBootcamp.setStatus(EventStatus.PLANNING);
            eventRepository.save(pythonBootcamp);
        }
    }
}
