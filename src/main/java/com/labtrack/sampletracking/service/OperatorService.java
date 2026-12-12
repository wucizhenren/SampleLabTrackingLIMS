
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.OperatorUser;
import com.labtrack.sampletracking.repository.OperatorRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OperatorService {

    private final OperatorRepository operatorRepository;

    public OperatorService(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    /**
     * 创建操作人员
     */
    public OperatorUser createOperator(OperatorUser operator) {

        if (operator == null) {
            throw new IllegalArgumentException("Operator cannot be null");
        }

        if (operator.getOperatorNo() == null ||
                operator.getOperatorNo().isBlank()) {
            throw new IllegalArgumentException(
                    "Operator number cannot be empty");
        }

        if (operator.getOperatorName() == null ||
                operator.getOperatorName().isBlank()) {
            throw new IllegalArgumentException(
                    "Operator name cannot be empty");
        }

        if (operatorRepository.findByOperatorNo(
                operator.getOperatorNo()).isPresent()) {
            throw new IllegalArgumentException(
                    "Operator number already exists: "
                            + operator.getOperatorNo());
        }

        return operatorRepository.save(operator);
    }

    /**
     * 根据 ID 查询操作人员
     */
    @Transactional(readOnly = true)
    public OperatorUser getOperatorById(Long id) {

        return operatorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Operator not found: " + id));
    }

    /**
     * 查询全部操作人员
     */
    @Transactional(readOnly = true)
    public List<OperatorUser> getAllOperators() {

        return operatorRepository.findAll();
    }

    /**
     * 根据姓名搜索操作人员
     */
    @Transactional(readOnly = true)
    public List<OperatorUser> searchOperators(String operatorName) {

        if (operatorName == null || operatorName.isBlank()) {
            return getAllOperators();
        }

        return operatorRepository.findByOperatorName(
                operatorName.trim());
    }

    /**
     * 更新操作人员信息
     */
    public OperatorUser updateOperator(
            Long id,
            OperatorUser updatedOperator) {

        if (updatedOperator == null) {
            throw new IllegalArgumentException(
                    "Updated operator cannot be null");
        }

        OperatorUser existingOperator = getOperatorById(id);

        String newOperatorNo = updatedOperator.getOperatorNo();

        if (newOperatorNo == null || newOperatorNo.isBlank()) {
            throw new IllegalArgumentException(
                    "Operator number cannot be empty");
        }

        if (!existingOperator.getOperatorNo().equals(newOperatorNo)
                && operatorRepository.findByOperatorNo(
                        newOperatorNo).isPresent()) {
            throw new IllegalArgumentException(
                    "Operator number already exists: " + newOperatorNo);
        }

        existingOperator.setOperatorNo(newOperatorNo);
        existingOperator.setOperatorName(
                updatedOperator.getOperatorName());
        existingOperator.setDepartment(
                updatedOperator.getDepartment());
        existingOperator.setRole(updatedOperator.getRole());
        existingOperator.setPhone(updatedOperator.getPhone());
        existingOperator.setEnabled(updatedOperator.getEnabled());

        return operatorRepository.save(existingOperator);
    }
}
