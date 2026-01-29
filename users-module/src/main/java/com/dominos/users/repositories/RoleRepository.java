package com.dominos.users.repositories;

import com.dominos.users.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    List<Role> findByIsSystemRoleTrue();

    List<Role> findByIsSystemRoleFalse();

    @Query("SELECT r FROM Role r ORDER BY r.priority DESC")
    List<Role> findAllOrderedByPriority();

    boolean existsByName(String name);
}
