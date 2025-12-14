package com.bento.bentoorderingsystem.controller;

import com.bento.bentoorderingsystem.dto.*;
import com.bento.bentoorderingsystem.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/order-items")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderItemController {

    private final OrderItemService orderItemService;

    /**
     * FR-06: 新增點餐內容
     * POST /api/v1/order-items
     */
    @PostMapping
    public ResponseEntity<OrderItemResponse> createOrderItem(
            @RequestBody CreateOrderItemRequest request) {
        OrderItemResponse response = orderItemService.createOrderItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * FR-07: 查詢訂餐團點餐清單
     * GET /api/v1/order-items?groupId=1
     */
    @GetMapping
    public ResponseEntity<List<OrderItemResponse>> getOrderItems(
            @RequestParam Long groupId) {
        List<OrderItemResponse> items = orderItemService.getOrderItems(groupId);
        return ResponseEntity.ok(items);
    }

    /**
     * FR-08: 修改點餐內容
     * PUT /api/v1/order-items/{itemId}
     * 請在Header中提供 X-User-Name
     */
    @PutMapping("/{itemId}")
    public ResponseEntity<OrderItemResponse> updateOrderItem(
            @PathVariable Long itemId,
            @RequestBody UpdateOrderItemRequest request,
            @RequestHeader(value = "X-User-Name", required = true) String userName) {
        OrderItemResponse response = orderItemService.updateOrderItem(itemId, request, userName);
        return ResponseEntity.ok(response);
    }

    /**
     * FR-09: 刪除點餐內容
     * DELETE /api/v1/order-items/{itemId}
     * 請在Header中提供 X-User-Name
     */
    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteOrderItem(
            @PathVariable Long itemId,
            @RequestHeader(value = "X-User-Name", required = true) String userName) {
        orderItemService.deleteOrderItem(itemId, userName);
        return ResponseEntity.noContent().build();
    }

    /**
     * FR-10: 查詢訂餐統計結果
     * GET /api/v1/order-items/summary?groupId=1
     */
    @GetMapping("/summary")
    public ResponseEntity<OrderSummaryResponse> getOrderSummary(
            @RequestParam Long groupId) {
        OrderSummaryResponse response = orderItemService.getOrderSummary(groupId);
        return ResponseEntity.ok(response);
    }
}
