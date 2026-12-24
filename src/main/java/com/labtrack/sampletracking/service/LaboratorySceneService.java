package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.response.BuildingResponse;
import com.labtrack.sampletracking.dto.response.LaboratoryAreaResponse;
import com.labtrack.sampletracking.dto.response.SceneInitializationResponse;
import com.labtrack.sampletracking.dto.response.SceneNodeResponse;
import com.labtrack.sampletracking.repository.BuildingRepository;
import com.labtrack.sampletracking.repository.LaboratoryAreaRepository;
import com.labtrack.sampletracking.repository.SceneNodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LaboratorySceneService {

    private final BuildingRepository buildingRepository;
    private final LaboratoryAreaRepository areaRepository;
    private final SceneNodeRepository nodeRepository;

    public LaboratorySceneService(
            BuildingRepository buildingRepository,
            LaboratoryAreaRepository areaRepository,
            SceneNodeRepository nodeRepository
    ) {
        this.buildingRepository = buildingRepository;
        this.areaRepository = areaRepository;
        this.nodeRepository = nodeRepository;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SceneInitializationResponse initialize() {
        var buildings = buildingRepository.findEnabledForScene().stream()
                .map(BuildingResponse::from)
                .toList();
        var areas = areaRepository.findEnabledForScene().stream()
                .map(LaboratoryAreaResponse::from)
                .toList();
        var nodes = nodeRepository.findEnabledForScene().stream()
                .map(SceneNodeResponse::from)
                .toList();

        return new SceneInitializationResponse(buildings, areas, nodes);
    }
}
