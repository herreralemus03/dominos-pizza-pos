package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    @Query("SELECT h FROM OrderStatusHistory h WHERE h.order.id = :orderId ORDER BY h.createdAt ASC")
    List<OrderStatusHistory> findByOrderIdOrderByCreatedAtAsc(@Param("orderId") Long orderId);

    @Query("SELECT h FROM OrderStatusHistory h WHERE h.changedBy = :userId ORDER BY h.createdAt DESC")
    List<OrderStatusHistory> findByChangedBy(@Param("userId") Long userId);

    @Query("SELECT h FROM OrderStatusHistory h WHERE h.newStatus = :status ORDER BY h.createdAt DESC")
    List<OrderStatusHistory> findByNewStatus(@Param("status") String status);
}
