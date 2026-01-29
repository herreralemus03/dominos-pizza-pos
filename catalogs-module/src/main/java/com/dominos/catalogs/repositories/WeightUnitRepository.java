package com.dominos.catalogs.repositories;

import com.dominos.catalogs.entities.WeightUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WeightUnitRepository extends JpaRepository<WeightUnit, Long> {
    List<WeightUnit> findByActiveTrue();
}
