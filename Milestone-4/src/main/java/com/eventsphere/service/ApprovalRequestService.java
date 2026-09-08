package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.ApprovalRequest;
import com.eventsphere.model.ApprovalStatus;
import com.eventsphere.model.Event;
import com.eventsphere.repository.ApprovalRequestRepository;
import com.eventsphere.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApprovalRequestService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final EventRepository eventRepository;

    public ApprovalRequestService(ApprovalRequestRepository approvalRequestRepository,
                                   EventRepository eventRepository) {
        this.approvalRequestRepository = approvalRequestRepository;
        this.eventRepository = eventRepository;
    }

    public List<ApprovalRequest> findAll() {
        return approvalRequestRepository.findAll();
    }

    public List<ApprovalRequest> findPending() {
        return approvalRequestRepository.findByStatusOrderByCreatedDateDesc(ApprovalStatus.PENDING);
    }

    public List<ApprovalRequest> findByOrganizer(String username) {
        List<ApprovalRequest> all = approvalRequestRepository.findAll();
        List<ApprovalRequest> result = new ArrayList<>();
        for (ApprovalRequest r : all) {
            if (r.getEvent() != null && r.getEvent().getOrganizer() != null
                    && username.equals(r.getEvent().getOrganizer().getUsername())) {
                result.add(r);
            }
        }
        return result;
    }

    public List<ApprovalRequest> findPendingByOrganizer(String username) {
        List<ApprovalRequest> all = findByOrganizer(username);
        List<ApprovalRequest> result = new ArrayList<>();
        for (ApprovalRequest r : all) {
            if (r.getStatus() == ApprovalStatus.PENDING) {
                result.add(r);
            }
        }
        return result;
    }

    public List<ApprovalRequest> findByEventId(Long eventId) {
        return approvalRequestRepository.findByEventIdOrderByCreatedDateDesc(eventId);
    }

    public ApprovalRequest findById(Long id) {
        return approvalRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found with id: " + id));
    }

    @Transactional
    public ApprovalRequest create(Long eventId, ApprovalRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        request.setEvent(event);
        request.setStatus(ApprovalStatus.PENDING);
        request.setCreatedDate(LocalDate.now());
        return approvalRequestRepository.save(request);
    }

    @Transactional
    public ApprovalRequest approve(Long id) {
        ApprovalRequest request = findById(id);
        request.setStatus(ApprovalStatus.APPROVED);
        return approvalRequestRepository.save(request);
    }

    @Transactional
    public ApprovalRequest reject(Long id) {
        ApprovalRequest request = findById(id);
        request.setStatus(ApprovalStatus.REJECTED);
        return approvalRequestRepository.save(request);
    }
}
