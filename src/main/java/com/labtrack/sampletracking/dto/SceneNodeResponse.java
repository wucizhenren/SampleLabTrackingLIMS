package com.labtrack.sampletracking.dto.response;

import com.labtrack.sampletracking.model.SceneNode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SceneNodeResponse(
        Long id,
        Long areaId,
        String nodeNo,
        String nodeName,
        String nodeType,
        BigDecimal posX,
        BigDecimal posY,
        BigDecimal posZ,
        String modelKey,
        String description,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SceneNodeResponse from(SceneNode node) {
        return new SceneNodeResponse(
                node.getId(),
                node.getArea().getId(),
                node.getNodeNo(),
                node.getNodeName(),
                node.getNodeType(),
                node.getPosX(),
                node.getPosY(),
                node.getPosZ(),
                node.getModelKey(),
                node.getDescription(),
                node.isEnabled(),
                node.getCreatedAt(),
                node.getUpdatedAt()
        );
    }
}
