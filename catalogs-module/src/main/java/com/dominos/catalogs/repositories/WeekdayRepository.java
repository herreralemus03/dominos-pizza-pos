package com.dominos.catalogs.repositories;

import com.dominos.catalogs.entities.Weekday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeekdayRepository extends JpaRepository<Weekday, Long> {
    List<Weekday> findByActiveTrue();
}
