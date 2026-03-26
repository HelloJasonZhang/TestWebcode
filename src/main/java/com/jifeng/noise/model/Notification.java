package com.jifeng.noise.model;  
import jakarta.persistence.*;  
import lombok.*;  
import java.time.LocalDateTime;  
@Entity @Table(name="notifications") @Data @Builder @NoArgsConstructor @AllArgsConstructor  
public class Notification {  
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;  
    private String title;  
    private String content;  
    @ManyToOne private User user;  
    private LocalDateTime createdAt;  
    @Builder.Default private boolean isRead = false;  
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }  
} 
