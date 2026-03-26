package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username; // 操作人
    private String action; // 操作类型：CREATE, UPDATE, DELETE, LOGIN, LOGOUT, DISPATCH, etc.
    private String entityType; // 实体类型：User, NoiseEvent, etc.
    private Long entityId; // 实体ID
    private String description; // 操作描述
    private String ipAddress; // IP地址
    
    @Lob
    private String details; // 详细信息（JSON格式）
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
