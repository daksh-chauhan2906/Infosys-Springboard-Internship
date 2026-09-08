package com.eventsphere.config;

import com.eventsphere.model.Event;
import com.eventsphere.model.NotificationType;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.NotificationRepository;
import com.eventsphere.service.NotificationService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class ScheduledTasks {

    private final EventRepository eventRepository;
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;

    public ScheduledTasks(EventRepository eventRepository,
                          NotificationService notificationService,
                          NotificationRepository notificationRepository) {
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void sendTomorrowReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDateTime tomorrowStart = tomorrow.atStartOfDay();
        LocalDateTime tomorrowEnd   = tomorrow.plusDays(1).atStartOfDay();
        // BUG-016 fix: only skip if a reminder was already created today
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        List<Event> events = eventRepository
                .findByStartDateTimeGreaterThanEqualOrderByStartDateTimeAsc(tomorrowStart);

        for (Event event : events) {
            if (event.getStartDateTime() != null
                    && !event.getStartDateTime().isBefore(tomorrowStart)
                    && event.getStartDateTime().isBefore(tomorrowEnd)) {

                // Dedup: skip if we already sent a reminder for this event today
                String msgPrefix = "Reminder: Event '" + event.getName() + "'";
                boolean alreadySent = notificationRepository
                        .existsByTypeAndMessageStartingWithAndCreatedDateAfter(
                                NotificationType.REMINDER, msgPrefix, todayStart);

                if (!alreadySent) {
                    notificationService.create(
                        "Reminder: Event '" + event.getName() +
                        "' starts tomorrow at " + event.getStartDateTime() + ".",
                        NotificationType.REMINDER, "organizer");
                }
            }
        }
    }
}
