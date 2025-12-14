package com.bento.bentoorderingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {
    private Long id;
    private Long groupId;
    private String userName;
    private String itemName;
    private String itemType;
    private Integer price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
