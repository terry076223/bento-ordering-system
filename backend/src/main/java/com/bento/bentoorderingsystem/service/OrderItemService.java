package com.bento.bentoorderingsystem.service;

import com.bento.bentoorderingsystem.dto.*;
import com.bento.bentoorderingsystem.entity.OrderGroup;
import com.bento.bentoorderingsystem.entity.OrderItem;
import com.bento.bentoorderingsystem.repository.OrderGroupRepository;
import com.bento.bentoorderingsystem.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderItemService {
    
    private final OrderItemRepository orderItemRepository;
    private final OrderGroupRepository orderGroupRepository;

    /**
     * FR-06: 新增點餐內容
     * 限制：
     * - 結單前才能新增
     * - 便當類型同一人僅限一筆
     */
    @Transactional
    public OrderItemResponse createOrderItem(CreateOrderItemRequest request) {
        // 驗證訂餐團存在
        OrderGroup orderGroup = orderGroupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new IllegalArgumentException("訂餐團不存在: " + request.getGroupId()));

        // 檢查訂餐團狀態
        if (!"OPEN".equals(orderGroup.getStatus())) {
            throw new IllegalStateException("訂餐團已結單，無法新增點餐");
        }

        // 檢查結單時間
        if (LocalDateTime.now().isAfter(orderGroup.getDeadline())) {
            throw new IllegalStateException("已超過結單時間，無法新增點餐");
        }

        // 若為MEAL類型，檢查是否已有該用戶的便當
        if ("MEAL".equals(request.getItemType())) {
            List<OrderItem> existingMeals = orderItemRepository
                    .findMealsByGroupIdAndUserName(request.getGroupId(), request.getUserName());
            if (!existingMeals.isEmpty()) {
                throw new IllegalStateException("同一人便當類型僅限一筆");
            }
        }

        OrderItem orderItem = OrderItem.builder()
                .orderGroup(orderGroup)
                .userName(request.getUserName())
                .itemName(request.getItemName())
                .itemType(request.getItemType())
                .price(request.getPrice())
                .build();

        OrderItem saved = orderItemRepository.save(orderItem);
        return mapToResponse(saved);
    }

    /**
     * FR-07: 查詢訂餐團點餐清單
     */
    @Transactional(readOnly = true)
    public List<OrderItemResponse> getOrderItems(Long groupId) {
        List<OrderItem> items = orderItemRepository.findByOrderGroupId(groupId);
        return items.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * FR-08: 修改點餐內容
     * 限制：
     * - 結單前才能修改
     * - 僅限修改自己的點餐
     */
    @Transactional
    public OrderItemResponse updateOrderItem(Long itemId, UpdateOrderItemRequest request, String userName) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("點餐記錄不存在: " + itemId));

        // 檢查是否為該用戶的點餐
        if (!orderItem.getUserName().equals(userName)) {
            throw new IllegalStateException("只能修改自己的點餐");
        }

        // 檢查訂餐團狀態
        OrderGroup orderGroup = orderItem.getOrderGroup();
        if (!"OPEN".equals(orderGroup.getStatus())) {
            throw new IllegalStateException("訂餐團已結單，無法修改點餐");
        }

        // 檢查結單時間
        if (LocalDateTime.now().isAfter(orderGroup.getDeadline())) {
            throw new IllegalStateException("已超過結單時間，無法修改點餐");
        }

        if (request.getItemName() != null) {
            orderItem.setItemName(request.getItemName());
        }
        if (request.getPrice() != null) {
            orderItem.setPrice(request.getPrice());
        }

        OrderItem updated = orderItemRepository.save(orderItem);
        return mapToResponse(updated);
    }

    /**
     * FR-09: 刪除點餐內容
     * 限制：結單前才能刪除
     */
    @Transactional
    public void deleteOrderItem(Long itemId, String userName) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("點餐記錄不存在: " + itemId));

        // 檢查是否為該用戶的點餐
        if (!orderItem.getUserName().equals(userName)) {
            throw new IllegalStateException("只能刪除自己的點餐");
        }

        // 檢查訂餐團狀態
        OrderGroup orderGroup = orderItem.getOrderGroup();
        if (!"OPEN".equals(orderGroup.getStatus())) {
            throw new IllegalStateException("訂餐團已結單，無法刪除點餐");
        }

        // 檢查結單時間
        if (LocalDateTime.now().isAfter(orderGroup.getDeadline())) {
            throw new IllegalStateException("已超過結單時間，無法刪除點餐");
        }

        orderItemRepository.delete(orderItem);
    }

    /**
     * FR-10: 查詢訂餐統計結果
     */
    @Transactional(readOnly = true)
    public OrderSummaryResponse getOrderSummary(Long groupId) {
        OrderGroup orderGroup = orderGroupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("訂餐團不存在: " + groupId));

        List<OrderItem> items = orderItemRepository.findByOrderGroupId(groupId);
        
        // 按用戶分組
        Map<String, List<OrderItem>> userItems = items.stream()
                .collect(Collectors.groupingBy(OrderItem::getUserName));

        List<OrderSummaryResponse.UserSummary> userSummaries = userItems.entrySet().stream()
                .map(entry -> {
                    String userName = entry.getKey();
                    List<OrderItem> userOrderItems = entry.getValue();
                    
                    int subtotal = userOrderItems.stream()
                            .mapToInt(OrderItem::getPrice)
                            .sum();

                    List<OrderSummaryResponse.ItemSummary> itemSummaries = userOrderItems.stream()
                            .map(item -> OrderSummaryResponse.ItemSummary.builder()
                                    .itemName(item.getItemName())
                                    .itemType(item.getItemType())
                                    .price(item.getPrice())
                                    .build())
                            .collect(Collectors.toList());

                    return OrderSummaryResponse.UserSummary.builder()
                            .userName(userName)
                            .items(itemSummaries)
                            .subtotal(subtotal)
                            .build();
                })
                .sorted(Comparator.comparing(OrderSummaryResponse.UserSummary::getUserName))
                .collect(Collectors.toList());

        int totalAmount = items.stream().mapToInt(OrderItem::getPrice).sum();

        return OrderSummaryResponse.builder()
                .groupId(groupId)
                .totalAmount(totalAmount)
                .userSummaries(userSummaries)
                .build();
    }

    private OrderItemResponse mapToResponse(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .groupId(orderItem.getOrderGroup().getId())
                .userName(orderItem.getUserName())
                .itemName(orderItem.getItemName())
                .itemType(orderItem.getItemType())
                .price(orderItem.getPrice())
                .createdAt(orderItem.getCreatedAt())
                .updatedAt(orderItem.getUpdatedAt())
                .build();
    }
}
