package com.eventsphere.repository;

import com.eventsphere.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByEventIdOrderByDateDesc(Long eventId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.event.id = :eventId")
    BigDecimal sumAmountByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
    BigDecimal sumAllAmounts();

    // BUG-028 fix: needed for cascade event deletion
    @Modifying
    @Transactional
    void deleteAllByEventId(Long eventId);
}
