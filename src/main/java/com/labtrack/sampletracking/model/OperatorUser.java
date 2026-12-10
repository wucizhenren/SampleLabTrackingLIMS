package com.labtrack.sampletracking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing an operator user.
 * Maps to the operator_user table in the database.
 */
@Entity
@Table(name = "operator_user")
public class OperatorUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operator_no", nullable = false, unique = true, length = 64)
    private String operatorNo;

    @Column(name = "operator_name", nullable = false, length = 50)
    private String operatorName;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "role", length = 32)
    private String role;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "enabled", nullable = false)
    private Integer enabled = 1;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public OperatorUser() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (enabled == null) {
            enabled = 1;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperatorNo() {
        return operatorNo;
    }

    public void setOperatorNo(String operatorNo) {
        this.operatorNo = operatorNo;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}