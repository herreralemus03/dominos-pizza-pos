package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderItemOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemOptionRepository extends JpaRepository<OrderItemOption, Long> {

    List<OrderItemOption> findByOrderItemId(Long orderItemId);

    @Query("SELECT o FROM OrderItemOption o WHERE o.orderItem.order.id = :orderId")
    List<OrderItemOption> findByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT o FROM OrderItemOption o WHERE o.orderItem.id IN :orderItemIds ORDER BY o.orderItem.id, o.optionGroup, o.optionName")
    List<OrderItemOption> findByOrderItemIds(@Param("orderItemIds") List<Long> orderItemIds);
}
