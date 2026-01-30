package com.dominos.orders.repositories;

import com.dominos.orders.entities.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByUserId(Long userId);

    Page<Order> findByUserId(Long userId, Pageable pageable);

    Page<Order> findByCashSession_Id(Long cashSessionId, Pageable pageable);

    List<Order> findByStatus(String status);

    Page<Order> findByStatus(String status, Pageable pageable);

    List<Order> findByOrderType(String orderType);

    List<Order> findByPaymentStatus(String paymentStatus);

    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT o FROM Order o WHERE o.userId = :userId AND o.status = :status")
    List<Order> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query("SELECT o FROM Order o WHERE o.customerEmail = :email ORDER BY o.createdAt DESC")
    List<Order> findByCustomerEmail(@Param("email") String email);

    @Query("SELECT o FROM Order o WHERE o.customerPhone = :phone ORDER BY o.createdAt DESC")
    List<Order> findByCustomerPhone(@Param("phone") String phone);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") String status);

    @Query("SELECT o FROM Order o WHERE o.status IN :statuses ORDER BY o.createdAt DESC")
    List<Order> findByStatusIn(@Param("statuses") List<String> statuses);

    @Query("SELECT o FROM Order o WHERE o.createdAt >= :date AND o.status != 'cancelled' ORDER BY o.createdAt DESC")
    List<Order> findRecentOrders(@Param("date") LocalDateTime date);

    @Query("SELECT o FROM Order o WHERE o.cashSession.id = :cashSessionId")
    Page<Order> findByCashSessionId(@Param("cashSessionId") Long cashSessionId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.cashSession.id = :cashSessionId AND o.paymentStatus = 'PAID'")
    BigDecimal getTotalSalesByCashSessionId(@Param("cashSessionId") Long cashSessionId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.cashSession.id = :cashSessionId AND o.status IN ('CANCELLED', 'REFUNDED')")
    BigDecimal getTotalRefundsByCashSessionId(@Param("cashSessionId") Long cashSessionId);

    @Query("SELECT COALESCE(SUM(o.taxAmount), 0) FROM Order o WHERE o.cashSession.id = :cashSessionId AND o.paymentStatus = 'PAID'")
    BigDecimal getTotalTaxesByCashSessionId(@Param("cashSessionId") Long cashSessionId);

    /**
     * Find order with items eagerly loaded
     */
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items " +
           "LEFT JOIN FETCH o.delivery " +
           "WHERE o.id = :orderId")
    Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);

    /**
     * Find order with payments eagerly loaded
     */
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.payments " +
           "WHERE o.id = :orderId")
    Optional<Order> findByIdWithPayments(@Param("orderId") Long orderId);
}
