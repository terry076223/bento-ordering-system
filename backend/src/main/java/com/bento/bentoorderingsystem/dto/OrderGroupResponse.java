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
public class OrderGroupResponse {
    private Long id;
    private String title;
    private String uploaderName;
    private String orderDate;
    private LocalDateTime deadline;
    private String menuImageUrl;
    private String status;
    private LocalDateTime menuUpdatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
