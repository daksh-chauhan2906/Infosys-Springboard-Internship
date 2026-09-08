package com.eventsphere.service;

import com.eventsphere.model.Notification;
import com.eventsphere.model.NotificationType;
import com.eventsphere.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> findAll() {
        return notificationRepository.findAllByOrderByCreatedDateDesc();
    }

    public List<Notification> findUnread() {
        return notificationRepository.findByReadStatusFalseOrderByCreatedDateDesc();
    }

    public long countUnread() {
        return notificationRepository.countByReadStatusFalse();
    }

    @Transactional
    public Notification create(String message, NotificationType type, String recipient) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setType(type);
        notification.setRecipient(recipient);
        notification.setCreatedDate(LocalDateTime.now());
        notification.setReadStatus(false);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setReadStatus(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllAsRead() {
        List<Notification> unread = notificationRepository.findByReadStatusFalseOrderByCreatedDateDesc();
        for (Notification n : unread) {
            n.setReadStatus(true);
            notificationRepository.save(n);
        }
    }
}
