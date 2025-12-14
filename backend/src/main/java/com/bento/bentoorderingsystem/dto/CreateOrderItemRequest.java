package com.bento.bentoorderingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderItemRequest {
    private Long groupId;
    private String userName;
    private String itemName;
    private String itemType;
    private Integer price;
}
