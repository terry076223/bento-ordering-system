package com.bento.bentoorderingsystem.controller;

import com.bento.bentoorderingsystem.dto.CreateOrderGroupRequest;
import com.bento.bentoorderingsystem.dto.OrderGroupResponse;
import com.bento.bentoorderingsystem.dto.UpdateOrderGroupRequest;
import com.bento.bentoorderingsystem.service.OrderGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/order-groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderGroupController {

    private final OrderGroupService orderGroupService;

    /**
     * FR-01: 建立訂餐團
     * POST /api/v1/order-groups
     */
    @PostMapping
    public ResponseEntity<OrderGroupResponse> createOrderGroup(
            @RequestBody CreateOrderGroupRequest request) {
        OrderGroupResponse response = orderGroupService.createOrderGroup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * FR-02: 查詢訂餐團清單（支援篩選）
     * GET /api/v1/order-groups?date=2025-12-14&status=OPEN
     */
    @GetMapping
    public ResponseEntity<List<OrderGroupResponse>> getOrderGroups(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status) {
        List<OrderGroupResponse> groups = orderGroupService.getOrderGroups(date, status);
        return ResponseEntity.ok(groups);
    }

    /**
     * FR-03: 查詢單一訂餐團
     * GET /api/v1/order-groups/{groupId}
     */
    @GetMapping("/{groupId}")
    public ResponseEntity<OrderGroupResponse> getOrderGroup(@PathVariable Long groupId) {
        OrderGroupResponse response = orderGroupService.getOrderGroup(groupId);
        return ResponseEntity.ok(response);
    }

    /**
     * FR-04: 更新訂餐團資訊
     * PUT /api/v1/order-groups/{groupId}
     */
    @PutMapping("/{groupId}")
    public ResponseEntity<OrderGroupResponse> updateOrderGroup(
            @PathVariable Long groupId,
            @RequestBody UpdateOrderGroupRequest request) {
        OrderGroupResponse response = orderGroupService.updateOrderGroup(groupId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * FR-05: 結單訂餐團
     * POST /api/v1/order-groups/{groupId}/close
     */
    @PostMapping("/{groupId}/close")
    public ResponseEntity<OrderGroupResponse> closeOrderGroup(@PathVariable Long groupId) {
        OrderGroupResponse response = orderGroupService.closeOrderGroup(groupId);
        return ResponseEntity.ok(response);
    }
}
