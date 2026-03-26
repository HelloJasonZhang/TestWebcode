package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User recipient; // 接收人

    private String title; // 消息标题
    
    @Lob
    private String content; // 消息内容

    private String type; // 消息类型：SYSTEM, EVENT_UPDATE, DISPATCH, RECTIFICATION, etc.
    
    @Builder.Default
    private boolean isRead = false; // 是否已读

    private Long relatedEventId; // 关联的事件ID（可选）

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
