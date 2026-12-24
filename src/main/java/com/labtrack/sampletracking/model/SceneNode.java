package com.labtrack.sampletracking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "scene_node",
        uniqueConstraints = @UniqueConstraint(name = "uk_scene_node_node_no", columnNames = "node_no"),
        indexes = {
                @Index(name = "idx_scene_node_area_id", columnList = "area_id"),
                @Index(name = "idx_scene_node_node_type", columnList = "node_type"),
                @Index(name = "idx_scene_node_enabled", columnList = "enabled")
        }
)
public class SceneNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_scene_node_area"))
    private LaboratoryArea area;

    @Column(name = "node_no", nullable = false, length = 64)
    private String nodeNo;

    @Column(name = "node_name", nullable = false, length = 100)
    private String nodeName;

    @Column(name = "node_type", nullable = false, length = 32)
    private String nodeType;

    @Column(name = "pos_x", nullable = false, precision = 12, scale = 4)
    private BigDecimal posX;

    @Column(name = "pos_y", nullable = false, precision = 12, scale = 4)
    private BigDecimal posY;

    @Column(name = "pos_z", nullable = false, precision = 12, scale = 4)
    private BigDecimal posZ;

    @Column(name = "model_key", length = 100)
    private String modelKey;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabled", nullable = false)
    private byte enabled = 1;

    @CreationTimestamp(source = SourceType.DB)
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "datetime")
    private LocalDateTime createdAt;

    @UpdateTimestamp(source = SourceType.DB)
    @Column(name = "updated_at", nullable = false, columnDefinition = "datetime")
    private LocalDateTime updatedAt;

    protected SceneNode() {
    }

    public SceneNode(LaboratoryArea area, String nodeNo, String nodeName, String nodeType,
            BigDecimal posX, BigDecimal posY, BigDecimal posZ, String modelKey, String description, boolean enabled) {
        update(area, nodeNo, nodeName, nodeType, posX, posY, posZ, modelKey, description, enabled);
    }

    public void update(LaboratoryArea area, String nodeNo, String nodeName, String nodeType,
            BigDecimal posX, BigDecimal posY, BigDecimal posZ, String modelKey, String description, boolean enabled) {
        this.area = area;
        this.nodeNo = nodeNo;
        this.nodeName = nodeName;
        this.nodeType = nodeType;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.modelKey = modelKey;
        this.description = description;
        this.enabled = (byte) (enabled ? 1 : 0);
    }

    public Long getId() {
        return id;
    }

    public LaboratoryArea getArea() {
        return area;
    }

    public String getNodeNo() {
        return nodeNo;
    }

    public String getNodeName() {
        return nodeName;
    }

    public String getNodeType() {
        return nodeType;
    }

    public BigDecimal getPosX() {
        return posX;
    }

    public BigDecimal getPosY() {
        return posY;
    }

    public BigDecimal getPosZ() {
        return posZ;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled == 1;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
