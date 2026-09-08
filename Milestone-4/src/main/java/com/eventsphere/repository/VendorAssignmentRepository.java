package com.eventsphere.repository;

import com.eventsphere.model.VendorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface VendorAssignmentRepository extends JpaRepository<VendorAssignment, Long> {

    List<VendorAssignment> findByEventId(Long eventId);

    boolean existsByEventIdAndVendorId(Long eventId, Long vendorId);

    void deleteByEventIdAndVendorId(Long eventId, Long vendorId);

    @Modifying
    @Transactional
    void deleteAllByVendorId(Long vendorId);

    // BUG-028 fix: needed for cascade event deletion
    @Modifying
    @Transactional
    void deleteAllByEventId(Long eventId);
}
