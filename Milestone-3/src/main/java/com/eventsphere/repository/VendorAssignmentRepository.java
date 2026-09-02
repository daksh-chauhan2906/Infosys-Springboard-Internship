package com.eventsphere.repository;

import com.eventsphere.model.VendorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorAssignmentRepository extends JpaRepository<VendorAssignment, Long> {

    List<VendorAssignment> findByEventId(Long eventId);

    boolean existsByEventIdAndVendorId(Long eventId, Long vendorId);

    void deleteByEventIdAndVendorId(Long eventId, Long vendorId);
}
