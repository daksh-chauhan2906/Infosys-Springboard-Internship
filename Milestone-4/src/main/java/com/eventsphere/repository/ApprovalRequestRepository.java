package com.eventsphere.repository;

import com.eventsphere.model.ApprovalRequest;
import com.eventsphere.model.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {

    List<ApprovalRequest> findByStatusOrderByCreatedDateDesc(ApprovalStatus status);

    List<ApprovalRequest> findByEventIdOrderByCreatedDateDesc(Long eventId);
}
