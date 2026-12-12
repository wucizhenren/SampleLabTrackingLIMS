
package com.labtrack.sampletracking.service;

import com.labtrack.sampletracking.model.TestItem;
import com.labtrack.sampletracking.repository.TestItemRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TestItemService {

    private final TestItemRepository testItemRepository;

    public TestItemService(
            TestItemRepository testItemRepository) {
        this.testItemRepository = testItemRepository;
    }

    /**
     * 创建检验项目
     */
    public TestItem createTestItem(TestItem testItem) {

        if (testItem == null) {
            throw new IllegalArgumentException(
                    "Test item cannot be null");
        }

        if (testItem.getItemCode() == null ||
                testItem.getItemCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Item code cannot be empty");
        }

        if (testItem.getItemName() == null ||
                testItem.getItemName().isBlank()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty");
        }

        if (testItem.getSpecimenType() == null ||
                testItem.getSpecimenType().isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        if (testItemRepository.findByItemCode(
                testItem.getItemCode()).isPresent()) {
            throw new IllegalArgumentException(
                    "Item code already exists: "
                            + testItem.getItemCode());
        }

        if (testItem.getEnabled() == null) {
            testItem.setEnabled(true);
        }

        return testItemRepository.save(testItem);
    }

    /**
     * 根据 ID 查询检验项目
     */
    @Transactional(readOnly = true)
    public TestItem getTestItemById(Long id) {

        return testItemRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Test item not found: " + id));
    }

    /**
     * 查询全部检验项目
     */
    @Transactional(readOnly = true)
    public List<TestItem> getAllTestItems() {

        return testItemRepository.findAll();
    }

    /**
     * 根据项目名称搜索
     */
    @Transactional(readOnly = true)
    public List<TestItem> searchByName(String itemName) {

        if (itemName == null || itemName.isBlank()) {
            return getAllTestItems();
        }

        return testItemRepository.findByItemName(
                itemName.trim());
    }

    /**
     * 根据样本类型搜索检验项目
     */
    @Transactional(readOnly = true)
    public List<TestItem> searchBySpecimenType(
            String specimenType) {

        if (specimenType == null ||
                specimenType.isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        return testItemRepository.findBySpecimenType(
                specimenType.trim());
    }

    /**
     * 修改检验项目信息
     */
    public TestItem updateTestItem(
            Long id,
            TestItem updatedTestItem) {

        if (updatedTestItem == null) {
            throw new IllegalArgumentException(
                    "Updated test item cannot be null");
        }

        TestItem existingItem = getTestItemById(id);

        if (updatedTestItem.getItemCode() == null ||
                updatedTestItem.getItemCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Item code cannot be empty");
        }

        if (updatedTestItem.getItemName() == null ||
                updatedTestItem.getItemName().isBlank()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty");
        }

        if (updatedTestItem.getSpecimenType() == null ||
                updatedTestItem.getSpecimenType().isBlank()) {
            throw new IllegalArgumentException(
                    "Specimen type cannot be empty");
        }

        testItemRepository.findByItemCode(
                updatedTestItem.getItemCode())
                .ifPresent(item -> {
                    if (!item.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Item code already exists: "
                                        + updatedTestItem.getItemCode());
                    }
                });

        existingItem.setItemCode(
                updatedTestItem.getItemCode());
        existingItem.setItemName(
                updatedTestItem.getItemName());
        existingItem.setSpecimenType(
                updatedTestItem.getSpecimenType());
        existingItem.setContainerType(
                updatedTestItem.getContainerType());
        existingItem.setDescription(
                updatedTestItem.getDescription());

        return testItemRepository.save(existingItem);
    }

    /**
     * 检查检验项目是否启用
     */
    @Transactional(readOnly = true)
    public boolean checkItemEnabled(Long id) {

        TestItem testItem = getTestItemById(id);

        return Boolean.TRUE.equals(testItem.getEnabled());
    }

    /**
     * 修改检验项目启用状态
     */
    public TestItem updateEnabled(
            Long id,
            Boolean enabled) {

        if (enabled == null) {
            throw new IllegalArgumentException(
                    "Enabled status cannot be null");
        }

        TestItem testItem = getTestItemById(id);
        testItem.setEnabled(enabled);

        return testItemRepository.save(testItem);
    }
}
