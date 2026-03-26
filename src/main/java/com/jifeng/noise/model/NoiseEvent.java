package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "noise_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoiseEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String caseNumber; // e.g. JF-20240304-001

    private String address;
    private String houseNumber;
    private Double lng;
    private Double lat;

    private String noiseType; // 施工/餐饮/广场舞/宠物/交通/其他
    private String occurrenceTime; // e.g. 2024-03-04 14:00-16:00
    private String impactScope; // e.g. 50m radius

    @Builder.Default
    @ElementCollection
    private List<String> mediaUrls = new ArrayList<>();

    @Lob
    private String decibelCurve; // Store as JSON [time, db]

    private Integer manualDecibel; // Hand-recorded decibel

    private String status; // ACCEPTANCE, DISPATCH, PENDING_ARRIVAL, PROCESSING, RECTIFICATION, REVIEW, CLOSED

    @Lob
    private String disposalRecord;
    
    @Lob
    private String rectificationRequirement;
    
    private LocalDateTime plannedReviewTime;

    @ManyToOne
    private User reporter;

    @ManyToOne
    private User assignee; // Property management or law enforcement
    
    @ManyToOne
    private User closedBy; // 结案操作人

    private LocalDateTime deadline;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private LocalDateTime warningNotificationSentAt; // 记录预警通知发送时间
    
    // 各状态处理时间点
    private LocalDateTime acceptanceTime; // 受理时间
    private LocalDateTime dispatchTime; // 派单时间
    private LocalDateTime arrivalTime; // 到场时间
    private LocalDateTime processingTime; // 处理时间
    private LocalDateTime rectificationTime; // 整改时间
    private LocalDateTime reviewTime; // 复核时间
    private LocalDateTime closedTime; // 结案时间

    @Builder.Default
    private boolean isDuplicate = false;
    private Long parentEventId; // If merged

    @Builder.Default
    @ElementCollection
    private List<String> cosignRecords = new ArrayList<>(); // Store JSON-like string or plain text for simplicity

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (caseNumber == null) {
            caseNumber = "JF-" + System.currentTimeMillis();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
