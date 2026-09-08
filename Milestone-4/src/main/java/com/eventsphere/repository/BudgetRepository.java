package com.eventsphere.repository;

import com.eventsphere.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByEventId(Long eventId);

    boolean existsByEventId(Long eventId);

    @Query("SELECT COALESCE(SUM(b.totalBudget), 0) FROM Budget b")
    BigDecimal sumAllBudgets();

    // BUG-028 fix: needed for cascade event deletion
    @Modifying
    @Transactional
    void deleteByEventId(Long eventId);
}
