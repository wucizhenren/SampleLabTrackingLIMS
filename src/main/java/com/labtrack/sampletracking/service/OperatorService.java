
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.OperatorRequest;
import com.labtrack.sampletracking.dto.response.OperatorResponse;
import com.labtrack.sampletracking.model.OperatorUser;
import com.labtrack.sampletracking.repository.OperatorRepository;
import com.labtrack.sampletracking.util.NumberGenerator;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OperatorService {

    private final OperatorRepository operatorRepository;

    public OperatorService(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    /**
     * 创建新的操作人员。
     */
    public OperatorResponse createOperator(OperatorRequest request) {

        OperatorUser operator = new OperatorUser();

        operator.setOperatorNo(NumberGenerator.generateOperatorNo());
        operator.setOperatorName(request.getOperatorName());
        operator.setDepartment(request.getDepartment());
        operator.setRole(request.getRole());
        operator.setPhone(request.getPhone());
        operator.setEnabled(1);

        OperatorUser savedOperator = operatorRepository.save(operator);

        return convertToOperatorResponse(savedOperator);
    }

    /**
     * 根据 ID 查询操作人员。
     */
    @NotNull
    @Transactional(readOnly = true)
    public OperatorResponse getOperatorById(Long id) {

        OperatorUser operator = operatorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Operator not found with ID: " + id));

        return convertToOperatorResponse(operator);
    }

    /**
     * 查询所有操作人员。
     */
    @Transactional(readOnly = true)
    public List<OperatorResponse> getAllOperators() {

        List<OperatorUser> operators = operatorRepository.findAll();

        return convertToOperatorResponse(operators);
    }

    /**
     * 根据操作人员姓名搜索。
     */
    @Transactional(readOnly = true)
    public List<OperatorResponse> searchOperators(String operatorName) {

        if (operatorName == null || operatorName.trim().isEmpty()) {
            return getAllOperators();
        }

        List<OperatorUser> operators =
                operatorRepository.findByOperatorName(operatorName.trim());

        return convertToOperatorResponse(operators);
    }

    /**
     * 修改操作人员信息。
     */
    public OperatorResponse updateOperator(
            Long id,
            OperatorRequest request) {

        OperatorUser operator = operatorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Operator not found with ID: " + id));

        operator.setOperatorName(request.getOperatorName());
        operator.setDepartment(request.getDepartment());
        operator.setRole(request.getRole());
        operator.setPhone(request.getPhone());

        OperatorUser updatedOperator = operatorRepository.save(operator);

        return convertToOperatorResponse(updatedOperator);
    }

    /**
     * 将 OperatorUser 转换为 OperatorResponse。
     */
    private OperatorResponse convertToOperatorResponse(
            OperatorUser operator) {

        if (operator == null) {
            return null;
        }

        OperatorResponse response = new OperatorResponse();

        response.setId(operator.getId());
        response.setOperatorNo(operator.getOperatorNo());
        response.setOperatorName(operator.getOperatorName());
        response.setDepartment(operator.getDepartment());
        response.setRole(operator.getRole());
        response.setPhone(operator.getPhone());
        response.setEnabled(
                operator.getEnabled() != null && operator.getEnabled() == 1);
        response.setCreatedAt(operator.getCreatedAt());

        return response;
    }

    /**
     * 将 OperatorUser 列表转换为 OperatorResponse 列表。
     */
    private List<OperatorResponse> convertToOperatorResponse(
            List<OperatorUser> operators) {

        return operators.stream()
                .map(this::convertToOperatorResponse)
                .collect(Collectors.toList());
    }
}
