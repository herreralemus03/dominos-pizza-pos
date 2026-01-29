package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderPaymentRepository extends JpaRepository<OrderPayment, Long> {

    List<OrderPayment> findByOrderId(Long orderId);

    Optional<OrderPayment> findByTransactionId(String transactionId);

    List<OrderPayment> findByPaymentStatus(String paymentStatus);

    @Query("SELECT op FROM OrderPayment op WHERE op.order.id = :orderId AND op.paymentStatus = 'completed'")
    List<OrderPayment> findCompletedPaymentsByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT SUM(op.amount) FROM OrderPayment op WHERE op.order.id = :orderId AND op.paymentStatus = 'completed'")
    BigDecimal getTotalPaidAmount(@Param("orderId") Long orderId);

    @Query("SELECT op FROM OrderPayment op WHERE op.paymentDate BETWEEN :startDate AND :endDate AND op.paymentStatus = 'completed'")
    List<OrderPayment> findCompletedPaymentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(op.amount) FROM OrderPayment op WHERE op.paymentDate BETWEEN :startDate AND :endDate AND op.paymentStatus = 'completed'")
    BigDecimal getTotalRevenueBetweenDates(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(op.amount), 0) FROM OrderPayment op WHERE op.order.cashSession.id = :cashSessionId AND op.paymentStatus = 'COMPLETED' AND UPPER(op.paymentMethodName) = 'EFECTIVO'")
    BigDecimal getCashPaymentsByCashSessionId(@Param("cashSessionId") Long cashSessionId);

    @Query("SELECT COALESCE(SUM(op.amount), 0) FROM OrderPayment op WHERE op.order.cashSession.id = :cashSessionId AND op.paymentStatus = 'COMPLETED' AND UPPER(op.paymentMethodName) != 'EFECTIVO'")
    BigDecimal getCardPaymentsByCashSessionId(@Param("cashSessionId") Long cashSessionId);

    @Query("SELECT COALESCE(SUM(op.amount), 0) FROM OrderPayment op WHERE op.order.cashSession.id = :cashSessionId AND op.paymentStatus = 'COMPLETED'")
    BigDecimal getTotalPaymentsByCashSessionId(@Param("cashSessionId") Long cashSessionId);
}
