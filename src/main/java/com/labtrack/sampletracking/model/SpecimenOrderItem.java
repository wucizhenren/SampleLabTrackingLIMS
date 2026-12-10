package com.labtrack.sampletracking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing the relationship between a specimen and an order item.
 * Maps to the specimen_order_item table in the database.
 */
@Entity
@Table(
        name = "specimen_order_item",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_specimen_order_item",
                        columnNames = {"specimen_id", "order_item_id"}
                )
        }
)
public class SpecimenOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "specimen_id", nullable = false)
    private Long specimenId;

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "linked_at", nullable = false)
    private LocalDateTime linkedAt;

    public SpecimenOrderItem() {
    }

    @PrePersist
    protected void onCreate() {
        if (linkedAt == null) {
            linkedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSpecimenId() {
        return specimenId;
    }

    public void setSpecimenId(Long specimenId) {
        this.specimenId = specimenId;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public LocalDateTime getLinkedAt() {
        return linkedAt;
    }

    public void setLinkedAt(LocalDateTime linkedAt) {
        this.linkedAt = linkedAt;
    }
}