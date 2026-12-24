package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.BuildingRequest;
import com.labtrack.sampletracking.dto.response.BuildingResponse;
import com.labtrack.sampletracking.model.Building;
import com.labtrack.sampletracking.repository.BuildingRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BuildingService {

    private final BuildingRepository repository;

    public BuildingService(BuildingRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public BuildingResponse get(Long id) {
        return BuildingResponse.from(find(id));
    }

    public BuildingResponse create(BuildingRequest request) {
        Building building = new Building(
                request.buildingNo().strip(),
                request.buildingName().strip(),
                request.buildingType(),
                request.description(),
                request.enabled() == null || request.enabled()
        );
        return BuildingResponse.from(repository.saveAndFlush(building));
    }

    public BuildingResponse update(Long id, BuildingRequest request) {
        Building building = find(id);
        building.update(
                request.buildingNo().strip(),
                request.buildingName().strip(),
                request.buildingType(),
                request.description(),
                request.enabled() == null ? building.isEnabled() : request.enabled()
        );
        repository.flush();
        return BuildingResponse.from(building);
    }

    private Building find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Building not found: " + id));
    }
}
