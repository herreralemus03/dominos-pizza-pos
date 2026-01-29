package com.dominos.users.repositories;

import com.dominos.users.entities.UserActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityLogRepository extends JpaRepository<UserActivityLog, Long> {

    List<UserActivityLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<UserActivityLog> findByActivityType(String activityType);

    List<UserActivityLog> findByUserIdAndActivityType(Long userId, String activityType);

    @Query("SELECT l FROM UserActivityLog l WHERE l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<UserActivityLog> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT l FROM UserActivityLog l WHERE l.user.id = :userId AND l.createdAt BETWEEN :startDate AND :endDate ORDER BY l.createdAt DESC")
    List<UserActivityLog> findByUserAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT l FROM UserActivityLog l WHERE l.entityType = :entityType AND l.entityId = :entityId ORDER BY l.createdAt DESC")
    List<UserActivityLog> findByEntity(@Param("entityType") String entityType, @Param("entityId") Long entityId);
}
