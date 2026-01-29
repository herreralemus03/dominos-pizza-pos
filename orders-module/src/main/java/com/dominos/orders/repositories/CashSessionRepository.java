package com.dominos.orders.repositories;

import com.dominos.orders.entities.CashSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CashSessionRepository extends JpaRepository<CashSession, Long> {

    @Query("SELECT c FROM CashSession c WHERE c.status = 'OPEN'")
    List<CashSession> findOpenSessions();

    @Query("SELECT c FROM CashSession c WHERE c.userId = :userId AND c.status = 'OPEN'")
    Optional<CashSession> findOpenSessionByUser(@Param("userId") Long userId);

    @Query("SELECT c FROM CashSession c WHERE c.userId = :userId ORDER BY c.openedAt DESC")
    List<CashSession> findByUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM CashSession c WHERE c.openedAt BETWEEN :startDate AND :endDate ORDER BY c.openedAt DESC")
    List<CashSession> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT c FROM CashSession c WHERE c.status = 'OPEN' ORDER BY c.openedAt DESC")
    Optional<CashSession> findLatestOpenSession();
}
