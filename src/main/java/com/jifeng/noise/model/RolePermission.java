package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "role_permission")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String role; // ADMIN, LAW_ENFORCEMENT, PROPERTY, RESIDENT

    @Column(nullable = false)
    private String permission; // 权限代码

    private String description; // 权限描述

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
