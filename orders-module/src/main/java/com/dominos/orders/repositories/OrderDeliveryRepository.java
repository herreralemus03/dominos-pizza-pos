package com.dominos.orders.repositories;

import com.dominos.orders.entities.OrderDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderDeliveryRepository extends JpaRepository<OrderDelivery, Long> {

    Optional<OrderDelivery> findByOrderId(Long orderId);

    List<OrderDelivery> findByDeliveryStatus(String deliveryStatus);

    List<OrderDelivery> findByDriverId(Long driverId);

    @Query("SELECT od FROM OrderDelivery od WHERE od.driverId = :driverId AND od.deliveryStatus = :status")
    List<OrderDelivery> findByDriverIdAndStatus(@Param("driverId") Long driverId, @Param("status") String status);

    @Query("SELECT od FROM OrderDelivery od WHERE od.deliveryStatus IN ('PENDING', 'ASSIGNED', 'IN_TRANSIT') ORDER BY od.createdAt ASC")
    List<OrderDelivery> findPendingDeliveries();

    @Query("SELECT COUNT(od) FROM OrderDelivery od WHERE od.driverId = :driverId AND od.deliveryStatus = 'IN_TRANSIT'")
    Long countActiveDeliveriesForDriver(@Param("driverId") Long driverId);
}
