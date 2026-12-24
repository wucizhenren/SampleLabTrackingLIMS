package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.SceneNodeRequest;
import com.labtrack.sampletracking.dto.response.SceneNodeResponse;
import com.labtrack.sampletracking.model.LaboratoryArea;
import com.labtrack.sampletracking.model.SceneNode;
import com.labtrack.sampletracking.repository.LaboratoryAreaRepository;
import com.labtrack.sampletracking.repository.SceneNodeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SceneNodeService {

    private final SceneNodeRepository repository;
    private final LaboratoryAreaRepository areaRepository;

    public SceneNodeService(SceneNodeRepository repository, LaboratoryAreaRepository areaRepository) {
        this.repository = repository;
        this.areaRepository = areaRepository;
    }

    @Transactional(readOnly = true)
    public SceneNodeResponse get(Long id) {
        return SceneNodeResponse.from(find(id));
    }

    public SceneNodeResponse create(SceneNodeRequest request) {
        LaboratoryArea area = findLaboratoryArea(request.areaId());
        SceneNode node = new SceneNode(
                area,
                request.nodeNo().strip(),
                request.nodeName().strip(),
                request.nodeType().strip(),
                request.posX(),
                request.posY(),
                request.posZ(),
                request.modelKey(),
                request.description(),
                request.enabled() == null || request.enabled()
        );
        return SceneNodeResponse.from(repository.saveAndFlush(node));
    }

    public SceneNodeResponse update(Long id, SceneNodeRequest request) {
        SceneNode node = find(id);
        LaboratoryArea area = findLaboratoryArea(request.areaId());
        node.update(
                area,
                request.nodeNo().strip(),
                request.nodeName().strip(),
                request.nodeType().strip(),
                request.posX(),
                request.posY(),
                request.posZ(),
                request.modelKey(),
                request.description(),
                request.enabled() == null ? node.isEnabled() : request.enabled()
        );
        repository.flush();
        return SceneNodeResponse.from(node);
    }

    @Transactional(readOnly = true)
    public void validateReference(Long id) {
        if (id != null && !repository.existsById(id)) {
            throw new EntityNotFoundException("Scene node not found: " + id);
        }
    }

    private SceneNode find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Scene node not found: " + id));
    }

    private LaboratoryArea findLaboratoryArea(Long id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Laboratory area not found: " + id));
    }
}
