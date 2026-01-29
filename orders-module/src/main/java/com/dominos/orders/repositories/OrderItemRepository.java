package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findBySellingProductId(Long sellingProductId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId AND oi.status = :status")
    List<OrderItem> findByOrderIdAndStatus(@Param("orderId") Long orderId, @Param("status") String status);

    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.sellingProductId = :productId")
    Long getTotalQuantitySold(@Param("productId") Long productId);

    @Query("SELECT oi.sellingProductId, SUM(oi.quantity) as totalQty FROM OrderItem oi " +
           "WHERE oi.order.createdAt >= :startDate GROUP BY oi.sellingProductId ORDER BY totalQty DESC")
    List<Object[]> findTopSellingProducts(@Param("startDate") java.time.LocalDateTime startDate);
}
