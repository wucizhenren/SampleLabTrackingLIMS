package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.LaboratoryAreaRequest;
import com.labtrack.sampletracking.dto.response.LaboratoryAreaResponse;
import com.labtrack.sampletracking.model.Building;
import com.labtrack.sampletracking.model.LaboratoryArea;
import com.labtrack.sampletracking.repository.BuildingRepository;
import com.labtrack.sampletracking.repository.LaboratoryAreaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LaboratoryAreaService {

    private final LaboratoryAreaRepository repository;
    private final BuildingRepository buildingRepository;

    public LaboratoryAreaService(LaboratoryAreaRepository repository, BuildingRepository buildingRepository) {
        this.repository = repository;
        this.buildingRepository = buildingRepository;
    }

    @Transactional(readOnly = true)
    public LaboratoryAreaResponse get(Long id) {
        return LaboratoryAreaResponse.from(find(id));
    }

    public LaboratoryAreaResponse create(LaboratoryAreaRequest request) {
        Building building = findBuilding(request.buildingId());
        LaboratoryArea area = new LaboratoryArea(
                building,
                request.areaNo().strip(),
                request.areaName().strip(),
                request.floorNo(),
                request.description(),
                request.enabled() == null || request.enabled()
        );
        return LaboratoryAreaResponse.from(repository.saveAndFlush(area));
    }

    public LaboratoryAreaResponse update(Long id, LaboratoryAreaRequest request) {
        LaboratoryArea area = find(id);
        Building building = findBuilding(request.buildingId());
        area.update(
                building,
                request.areaNo().strip(),
                request.areaName().strip(),
                request.floorNo(),
                request.description(),
                request.enabled() == null ? area.isEnabled() : request.enabled()
        );
        repository.flush();
        return LaboratoryAreaResponse.from(area);
    }

    private LaboratoryArea find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Laboratory area not found: " + id));
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Building not found: " + id));
    }
}
