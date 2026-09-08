package com.eventsphere.repository;

import com.eventsphere.model.Notification;
import com.eventsphere.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findAllByOrderByCreatedDateDesc();

    List<Notification> findByReadStatusFalseOrderByCreatedDateDesc();

    long countByReadStatusFalse();

    boolean existsByTypeAndMessageStartingWithAndCreatedDateAfter(
            NotificationType type, String messagePrefix, LocalDateTime after);
}
