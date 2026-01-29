package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRefundRepository extends JpaRepository<OrderRefund, Long> {

    List<OrderRefund> findByOrderId(Long orderId);

    Optional<OrderRefund> findByTransactionId(String transactionId);

    List<OrderRefund> findByStatus(String refundStatus);

    @Query("SELECT SUM(r.amount) FROM OrderRefund r WHERE r.order.id = :orderId AND r.status = 'completed'")
    BigDecimal getTotalRefundedAmount(@Param("orderId") Long orderId);

    @Query("SELECT r FROM OrderRefund r WHERE r.status = 'pending' ORDER BY r.createdAt ASC")
    List<OrderRefund> findPendingRefunds();

    @Query("SELECT r FROM OrderRefund r WHERE r.processedAt BETWEEN :startDate AND :endDate AND r.status = 'completed'")
    List<OrderRefund> findCompletedRefundsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM OrderRefund r WHERE r.order.cashSession.id = :cashSessionId")
    BigDecimal getTotalRefundsByCashSessionId(@Param("cashSessionId") Long cashSessionId);
}
