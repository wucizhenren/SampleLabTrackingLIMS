package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    @Query("select b from Building b where b.enabled = 1 order by b.id")
    List<Building> findEnabledForScene();
}
