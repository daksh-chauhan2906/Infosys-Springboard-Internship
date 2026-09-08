package com.eventsphere.repository;

import com.eventsphere.model.ResourceAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long> {

    List<ResourceAllocation> findByEventId(Long eventId);

    List<ResourceAllocation> findByResourceId(Long resourceId);

    @Modifying
    @Transactional
    void deleteAllByEventId(Long eventId);

    @Modifying
    @Transactional
    void deleteAllByResourceId(Long resourceId);

    @Query("SELECT COALESCE(SUM(ra.quantity), 0) FROM ResourceAllocation ra WHERE ra.resource.id = :resourceId")
    int sumAllocatedQuantityByResourceId(@Param("resourceId") Long resourceId);

    @Query("SELECT COALESCE(SUM(ra.quantity), 0) FROM ResourceAllocation ra " +
           "WHERE ra.resource.id = :resourceId " +
           "AND ra.event.id <> :excludeEventId " +
           "AND ra.effectiveStart < :windowEnd " +
           "AND ra.effectiveEnd > :windowStart")
    int sumOverlappingQuantity(
            @Param("resourceId") Long resourceId,
            @Param("excludeEventId") Long excludeEventId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd);
}
