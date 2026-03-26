package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "grids")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Grid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String gridName; // 网格名称，如"东城街道"、"西城社区"

    private String gridCode; // 网格编码，如"GRID-001"

    @Lob
    private String description; // 网格描述

    @Lob
    private String coverageArea; // 覆盖区域描述，如"包括XX路、XX小区"

    @ManyToOne
    private User manager; // 网格负责人

    private Boolean active; // 是否启用

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
