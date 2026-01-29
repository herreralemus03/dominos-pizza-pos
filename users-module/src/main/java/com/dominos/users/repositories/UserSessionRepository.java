package com.dominos.users.repositories;

import com.dominos.users.entities.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByToken(String token);

    Optional<UserSession> findBySessionToken(String sessionToken);

    Optional<UserSession> findByRefreshToken(String refreshToken);

    List<UserSession> findByUserIdAndIsActiveTrue(Long userId);

    List<UserSession> findByUserId(Long userId);

    @Query("SELECT s FROM UserSession s WHERE s.expiresAt < :now AND s.isActive = true")
    List<UserSession> findExpiredActiveSessions(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM UserSession s WHERE s.lastActivityAt < :dateTime AND s.isActive = true")
    List<UserSession> findInactiveSessions(@Param("dateTime") LocalDateTime dateTime);
}
