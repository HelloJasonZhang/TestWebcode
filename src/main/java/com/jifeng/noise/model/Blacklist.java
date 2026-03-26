package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blacklist")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Blacklist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phone; // 手机号
    
    private String email; // 邮箱
    
    private String reason; // 拉黑原因
    
    @ManyToOne
    private User createdBy; // 操作人
    
    @Builder.Default
    private boolean active = true; // 是否生效
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime expiresAt; // 过期时间（可选，null表示永久）
}
