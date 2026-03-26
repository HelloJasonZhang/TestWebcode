package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "system_config")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String configKey; // 配置键：noise_threshold, processing_time_limit, etc.

    private String configValue; // 配置值

    private String description; // 配置描述

    private String category; // 配置分类：THRESHOLD, TIME_LIMIT, PERMISSION, GRID
}
