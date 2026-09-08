package com.eventsphere.repository;

import com.eventsphere.model.Sponsorship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SponsorshipRepository extends JpaRepository<Sponsorship, Long> {

    List<Sponsorship> findByEventIdOrderByDateDesc(Long eventId);

    List<Sponsorship> findBySponsorId(Long sponsorId);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Sponsorship s WHERE s.event.id = :eventId")
    BigDecimal sumAmountByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Sponsorship s")
    BigDecimal sumAllAmounts();

    // BUG-028 fix: needed for cascade event deletion
    @Modifying
    @Transactional
    void deleteAllByEventId(Long eventId);
}
