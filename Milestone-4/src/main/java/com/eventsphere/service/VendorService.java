package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.NotificationType;
import com.eventsphere.model.Vendor;
import com.eventsphere.model.VendorAssignment;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.VendorAssignmentRepository;
import com.eventsphere.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final VendorAssignmentRepository vendorAssignmentRepository;
    private final EventRepository eventRepository;
    private final NotificationService notificationService;

    public VendorService(VendorRepository vendorRepository,
                         VendorAssignmentRepository vendorAssignmentRepository,
                         EventRepository eventRepository,
                         NotificationService notificationService) {
        this.vendorRepository = vendorRepository;
        this.vendorAssignmentRepository = vendorAssignmentRepository;
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
    }

    public List<Vendor> findAll() {
        return vendorRepository.findAll();
    }

    public Vendor findById(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));
    }

    public List<Vendor> search(String query) {
        return vendorRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query);
    }

    @Transactional
    public Vendor save(Vendor vendor) {
        return vendorRepository.save(vendor);
    }

    @Transactional
    public Vendor update(Long id, Vendor form) {
        Vendor existing = findById(id);
        existing.setName(form.getName());
        existing.setService(form.getService());
        existing.setEmail(form.getEmail());
        existing.setPhone(form.getPhone());
        return vendorRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        findById(id); // ensure exists
        // BUG-018 fix: targeted delete instead of loading all assignments into memory
        vendorAssignmentRepository.deleteAllByVendorId(id);
        vendorRepository.deleteById(id);
    }

    public List<VendorAssignment> findAssignmentsByEventId(Long eventId) {
        return vendorAssignmentRepository.findByEventId(eventId);
    }

    @Transactional
    public VendorAssignment assignVendor(Long eventId, Long vendorId) {
        if (vendorAssignmentRepository.existsByEventIdAndVendorId(eventId, vendorId)) {
            throw new IllegalStateException("This vendor is already assigned to this event.");
        }
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Vendor vendor = findById(vendorId);
        VendorAssignment assignment = new VendorAssignment();
        assignment.setEvent(event);
        assignment.setVendor(vendor);
        VendorAssignment saved = vendorAssignmentRepository.save(assignment);
        notificationService.create(
            "Vendor " + vendor.getName() + " assigned to " + event.getName() + ".",
            NotificationType.VENDOR_ASSIGNMENT, "organizer");
        return saved;
    }

    @Transactional
    public void removeAssignment(Long assignmentId) {
        if (!vendorAssignmentRepository.existsById(assignmentId)) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assignmentId);
        }
        vendorAssignmentRepository.deleteById(assignmentId);
    }
}
