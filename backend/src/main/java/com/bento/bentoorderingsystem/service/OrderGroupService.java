package com.bento.bentoorderingsystem.service;

import com.bento.bentoorderingsystem.dto.CreateOrderGroupRequest;
import com.bento.bentoorderingsystem.dto.OrderGroupResponse;
import com.bento.bentoorderingsystem.dto.UpdateOrderGroupRequest;
import com.bento.bentoorderingsystem.entity.OrderGroup;
import com.bento.bentoorderingsystem.repository.OrderGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderGroupService {
    
    private final OrderGroupRepository orderGroupRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * FR-01: 建立訂餐團
     */
    @Transactional
    public OrderGroupResponse createOrderGroup(CreateOrderGroupRequest request) {
        OrderGroup orderGroup = OrderGroup.builder()
                .title(request.getTitle())
                .uploaderName(request.getUploaderName())
                .orderDate(LocalDate.now().format(DATE_FORMATTER))
                .deadline(request.getDeadline())
                .menuImageUrl(request.getMenuImageUrl())
                .status("OPEN")
                .build();

        OrderGroup saved = orderGroupRepository.save(orderGroup);
        return mapToResponse(saved);
    }

    /**
     * FR-02: 查詢訂餐團清單 (支援篩選)
     */
    @Transactional(readOnly = true)
    public List<OrderGroupResponse> getOrderGroups(String date, String status) {
        List<OrderGroup> groups;

        if (date != null && status != null) {
            groups = orderGroupRepository.findByOrderDateAndStatus(date, status);
        } else if (date != null) {
            groups = orderGroupRepository.findByOrderDate(date);
        } else if (status != null) {
            groups = orderGroupRepository.findByStatus(status);
        } else {
            groups = orderGroupRepository.findAllOrderedByCreatedAtDesc();
        }

        return groups.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * FR-03: 查詢單一訂餐團
     */
    @Transactional(readOnly = true)
    public OrderGroupResponse getOrderGroup(Long groupId) {
        OrderGroup orderGroup = orderGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("訂餐團不存在: " + groupId));
        return mapToResponse(orderGroup);
    }

    /**
     * FR-04: 更新訂餐團資訊 (僅限OPEN狀態)
     */
    @Transactional
    public OrderGroupResponse updateOrderGroup(Long groupId, UpdateOrderGroupRequest request) {
        OrderGroup orderGroup = orderGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("訂餐團不存在: " + groupId));

        if (!"OPEN".equals(orderGroup.getStatus())) {
            throw new IllegalStateException("只能編輯未結單的訂餐團");
        }

        if (request.getDeadline() != null) {
            orderGroup.setDeadline(request.getDeadline());
        }
        if (request.getMenuImageUrl() != null) {
            orderGroup.setMenuImageUrl(request.getMenuImageUrl());
            orderGroup.setMenuUpdatedAt(LocalDateTime.now());
        }

        OrderGroup updated = orderGroupRepository.save(orderGroup);
        return mapToResponse(updated);
    }

    /**
     * FR-05: 結單訂餐團
     */
    @Transactional
    public OrderGroupResponse closeOrderGroup(Long groupId) {
        OrderGroup orderGroup = orderGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("訂餐團不存在: " + groupId));

        if (!"OPEN".equals(orderGroup.getStatus())) {
            throw new IllegalStateException("訂餐團已結單或已取消");
        }

        orderGroup.setStatus("CLOSED");
        OrderGroup updated = orderGroupRepository.save(orderGroup);
        return mapToResponse(updated);
    }

    private OrderGroupResponse mapToResponse(OrderGroup orderGroup) {
        return OrderGroupResponse.builder()
                .id(orderGroup.getId())
                .title(orderGroup.getTitle())
                .uploaderName(orderGroup.getUploaderName())
                .orderDate(orderGroup.getOrderDate())
                .deadline(orderGroup.getDeadline())
                .menuImageUrl(orderGroup.getMenuImageUrl())
                .status(orderGroup.getStatus())
                .menuUpdatedAt(orderGroup.getMenuUpdatedAt())
                .createdAt(orderGroup.getCreatedAt())
                .updatedAt(orderGroup.getUpdatedAt())
                .build();
    }
}
