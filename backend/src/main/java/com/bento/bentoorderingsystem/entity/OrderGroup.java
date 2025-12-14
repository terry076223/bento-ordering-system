package com.bento.bentoorderingsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String uploaderName;

    @Column(nullable = false)
    private String orderDate;

    @Column(nullable = false)
    private LocalDateTime deadline;

    private String menuImageUrl;

    @Column(nullable = false)
    @Builder.Default
    private String status = "OPEN"; // OPEN / CLOSED / CANCELLED

    private LocalDateTime menuUpdatedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
