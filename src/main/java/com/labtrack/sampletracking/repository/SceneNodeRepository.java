package com.labtrack.sampletracking.repository;

import com.labtrack.sampletracking.model.SceneNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SceneNodeRepository extends JpaRepository<SceneNode, Long> {

    @Query("select n from SceneNode n where n.enabled = 1 and n.area.enabled = 1 and n.area.building.enabled = 1 order by n.id")
    List<SceneNode> findEnabledForScene();
}
