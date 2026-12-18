
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.dto.request.TestItemRequest;
import com.labtrack.sampletracking.dto.response.TestItemResponse;
import com.labtrack.sampletracking.model.TestItem;
import com.labtrack.sampletracking.repository.TestItemRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for test item operations.
 */
@Service
@Transactional
public class TestItemService {

    private final TestItemRepository testItemRepository;

    public TestItemService(TestItemRepository testItemRepository) {
        this.testItemRepository = testItemRepository;
    }

    /**
     * 创建检验项目
     */
    public TestItemResponse createTestItem(TestItemRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Test item request cannot be null");
        }

        // 检查项目编码是否已经存在
        TestItem existingItem =
                testItemRepository.findByItemCode(
                        request.getItemCode());

        if (existingItem != null) {
            throw new IllegalArgumentException(
                    "Item code already exists: "
                            + request.getItemCode());
        }

        TestItem testItem = new TestItem();

        testItem.setItemCode(request.getItemCode());
        testItem.setItemName(request.getItemName());
        testItem.setSpecimenType(request.getSpecimenType());
        testItem.setContainerType(request.getContainerType());
        testItem.setDescription(request.getDescription());

        // 数据库中 enabled 默认值为 1
        testItem.setEnabled(1);

        TestItem savedItem = testItemRepository.save(testItem);

        return convertToResponse(savedItem);
    }

    /**
     * 根据 ID 查询检验项目
     */
    @Transactional(readOnly = true)
    public TestItemResponse getTestItemById(Long id) {

        TestItem testItem = testItemRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test item not found with ID: " + id));

        return convertToResponse(testItem);
    }

    /**
     * 查询全部检验项目
     */
    @Transactional(readOnly = true)
    public List<TestItemResponse> getAllTestItems() {

        List<TestItem> testItems = testItemRepository.findAll();

        return convertToResponseList(testItems);
    }

    /**
     * 根据项目名称搜索
     */
    @Transactional(readOnly = true)
    public List<TestItemResponse> searchByName(String itemName) {

        List<TestItem> testItems;

        if (itemName == null || itemName.trim().isEmpty()) {
            testItems = testItemRepository.findAll();
        } else {
            testItems = testItemRepository.findByItemName(
                    itemName.trim());
        }

        return convertToResponseList(testItems);
    }

    /**
     * 根据样本类型搜索检验项目
     */
    @Transactional(readOnly = true)
    public List<TestItemResponse> searchBySpecimenType(
            String specimenType) {

        if (specimenType == null ||
                specimenType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        List<TestItem> testItems =
                testItemRepository.findBySpecimenType(
                        specimenType.trim());

        return convertToResponseList(testItems);
    }

    /**
     * 修改检验项目信息
     */
    public TestItemResponse updateTestItem(
            Long id,
            TestItemRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Test item request cannot be null");
        }

        TestItem existingItem = testItemRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test item not found with ID: " + id));

        // 检查新编码是否与其他项目重复
        TestItem itemWithSameCode =
                testItemRepository.findByItemCode(
                        request.getItemCode());

        if (itemWithSameCode != null &&
                !itemWithSameCode.getId().equals(id)) {

            throw new IllegalArgumentException(
                    "Item code already exists: "
                            + request.getItemCode());
        }

        existingItem.setItemCode(request.getItemCode());
        existingItem.setItemName(request.getItemName());
        existingItem.setSpecimenType(request.getSpecimenType());
        existingItem.setContainerType(request.getContainerType());
        existingItem.setDescription(request.getDescription());

        // 不修改 enabled，保留原有启用状态

        TestItem updatedItem =
                testItemRepository.save(existingItem);

        return convertToResponse(updatedItem);
    }

    /**
     * 检查检验项目是否启用
     */
    @Transactional(readOnly = true)
    public boolean checkItemEnabled(Long id) {

        TestItem testItem = testItemRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test item not found with ID: " + id));

        return Integer.valueOf(1).equals(
                testItem.getEnabled());
    }

    /**
     * 修改检验项目启用状态
     */
    public TestItemResponse updateEnabled(
            Long id,
            Boolean enabled) {

        if (enabled == null) {
            throw new IllegalArgumentException(
                    "Enabled status cannot be null");
        }

        TestItem testItem = testItemRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test item not found with ID: " + id));

        // Boolean 转换为数据库使用的 Integer
        testItem.setEnabled(enabled ? 1 : 0);

        TestItem updatedItem =
                testItemRepository.save(testItem);

        return convertToResponse(updatedItem);
    }

    /**
     * 将 TestItem 转换为 TestItemResponse
     */
    private TestItemResponse convertToResponse(TestItem testItem) {

        if (testItem == null) {
            return null;
        }

        TestItemResponse response = new TestItemResponse();

        response.setId(testItem.getId());
        response.setItemCode(testItem.getItemCode());
        response.setItemName(testItem.getItemName());
        response.setSpecimenType(testItem.getSpecimenType());
        response.setContainerType(testItem.getContainerType());
        response.setDescription(testItem.getDescription());

        response.setEnabled(
                Integer.valueOf(1).equals(testItem.getEnabled()));

        return response;
    }

    /**
     * 将 TestItem 列表转换为 TestItemResponse 列表
     */
    private List<TestItemResponse> convertToResponseList(
            List<TestItem> testItems) {

        List<TestItemResponse> responses = new ArrayList<>();

        if (testItems == null) {
            return responses;
        }

        for (TestItem testItem : testItems) {
            responses.add(convertToResponse(testItem));
        }

        return responses;
    }
}
