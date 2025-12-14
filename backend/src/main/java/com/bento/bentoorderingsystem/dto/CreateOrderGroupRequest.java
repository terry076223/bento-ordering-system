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
public class CreateOrderGroupRequest {
    private String title;
    private String uploaderName;
    private LocalDateTime deadline;
    private String menuImageUrl;
}
