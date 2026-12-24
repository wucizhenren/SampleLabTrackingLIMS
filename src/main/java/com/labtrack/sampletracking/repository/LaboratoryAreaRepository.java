package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.LaboratoryArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LaboratoryAreaRepository extends JpaRepository<LaboratoryArea, Long> {

    @Query("select a from LaboratoryArea a where a.enabled = 1 and a.building.enabled = 1 order by a.id")
    List<LaboratoryArea> findEnabledForScene();
}
