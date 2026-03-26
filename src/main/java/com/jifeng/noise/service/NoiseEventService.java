package com.jifeng.noise.service;

import com.jifeng.noise.model.NoiseEvent;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NoiseEventService {

    @Autowired
    private NoiseEventRepository noiseEventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    /**
     * 解析日期时间字符串，返回LocalDateTime
     * 支持格式：2024-03-04T21:30 (datetime-local格式)
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            // datetime-local 格式：yyyy-MM-ddTHH:mm
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            System.err.println("解析日期时间失败: " + dateTimeStr + ", 错误: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 判断两个时间点的距离是否不超过24小时
     */
    private boolean isWithin24Hours(String time1, String time2) {
        LocalDateTime dt1 = parseDateTime(time1);
        LocalDateTime dt2 = parseDateTime(time2);
        
        if (dt1 == null || dt2 == null) {
            return false;
        }
        
        // 计算两个时间点之间的小时差
        long hoursDiff = Math.abs(ChronoUnit.HOURS.between(dt1, dt2));
        
        // 判断是否不超过24小时
        return hoursDiff <= 24;
    }

    public NoiseEvent createEvent(NoiseEvent event) {
        // 清理地址前后空格
        if (event.getAddress() != null) {
            event.setAddress(event.getAddress().trim());
        }
        
        // Check for duplicates: same address + same type + time within 24 hours
        // 查询更大范围（48小时）以确保能找到所有可能的重复事件
        List<NoiseEvent> potentialDuplicates = noiseEventRepository.findPotentialDuplicates(
            event.getAddress(), 
            event.getNoiseType(), 
            LocalDateTime.now().minusHours(48)
        );

        System.out.println("=== 事件合并检查 ===");
        System.out.println("新事件地址: [" + event.getAddress() + "]");
        System.out.println("新事件类型: " + event.getNoiseType());
        System.out.println("新事件时间: " + event.getOccurrenceTime());
        System.out.println("找到潜在重复事件数量: " + potentialDuplicates.size());

        // 检查时间点距离是否不超过24小时
        for (NoiseEvent candidate : potentialDuplicates) {
            System.out.println("  检查候选事件 ID=" + candidate.getId() + ", 地址=[" + candidate.getAddress() + "], 时间=" + candidate.getOccurrenceTime());
            if (isWithin24Hours(event.getOccurrenceTime(), candidate.getOccurrenceTime())) {
                event.setDuplicate(true);
                event.setParentEventId(candidate.getId());
                System.out.println("✓ 检测到重复事件：");
                System.out.println("  新事件时间: " + event.getOccurrenceTime());
                System.out.println("  已有事件时间: " + candidate.getOccurrenceTime());
                System.out.println("  时间差: " + Math.abs(ChronoUnit.HOURS.between(
                    parseDateTime(event.getOccurrenceTime()), 
                    parseDateTime(candidate.getOccurrenceTime()))) + " 小时");
                System.out.println("  关联主事件ID: " + candidate.getId());
                break;
            } else {
                System.out.println("  ✗ 时间差超过24小时，不合并");
            }
        }
        
        if (!event.isDuplicate()) {
            System.out.println("✗ 未检测到重复事件，创建为独立事件");
        }

        // Set deadline based on ACCEPTANCE status config
        LocalDateTime now = LocalDateTime.now();
        // 不在创建时设置acceptanceTime，等到确认受理时再设置
        int deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.acceptance", 24);
        event.setDeadline(now.plusMinutes(deadlineMinutes));
        event.setStatus("ACCEPTANCE");

        return noiseEventRepository.save(event);
    }
    
    /**
     * 根据状态更新超时时间
     */
    public void updateDeadlineByStatus(NoiseEvent event) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime baseTime = now; // 基准时间，默认为当前时间
        int deadlineMinutes;
        
        // 记录状态变更时间点，并根据上一个节点的时间计算超时时间
        switch (event.getStatus()) {
            case "ACCEPTANCE":
                // ACCEPTANCE状态是初始状态，不需要记录时间
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.acceptance", 24);
                break;
            case "DISPATCH":
                // 从ACCEPTANCE变为DISPATCH时，记录受理完成时间
                event.setAcceptanceTime(now);
                // 基于受理时间计算
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.dispatch", 2);
                break;
            case "PENDING_ARRIVAL":
                // 从DISPATCH变为PENDING_ARRIVAL时，记录派单完成时间
                event.setDispatchTime(now);
                // 基于派单时间计算
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.arrival", 4);
                break;
            case "PROCESSING":
                // 从PENDING_ARRIVAL变为PROCESSING时，记录到场时间
                event.setArrivalTime(now);
                // 基于到场时间计算
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.processing", 72);
                break;
            case "RECTIFICATION":
                // 从PROCESSING变为RECTIFICATION时，记录处理完成时间
                event.setProcessingTime(now);
                // 基于处理时间计算
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.processing", 72);
                break;
            case "REVIEW":
                // 从RECTIFICATION变为REVIEW时，记录整改完成时间
                event.setRectificationTime(now);
                // 基于整改时间计算
                baseTime = now;
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.processing", 72);
                break;
            case "CLOSED":
                // 从REVIEW变为CLOSED时，记录复核完成时间
                event.setReviewTime(now);
                event.setClosedTime(now);
                // 已结案，不需要超时时间
                event.setDeadline(null);
                return;
            default:
                deadlineMinutes = systemConfigService.getTimeLimitInMinutes("time.limit.processing", 72);
                break;
        }
        
        event.setDeadline(baseTime.plusMinutes(deadlineMinutes));
        // 重置预警通知标记
        event.setWarningNotificationSentAt(null);
    }

    @Scheduled(fixedRate = 10000) // Every 10 seconds
    public void monitorDeadlines() {
        List<NoiseEvent> events = noiseEventRepository.findAll();
        List<User> admins = userRepository.findByRole("ADMIN");
        LocalDateTime now = LocalDateTime.now();

        for (NoiseEvent event : events) {
            if (!"CLOSED".equals(event.getStatus()) && event.getDeadline() != null) {
                
                // 1. 超时前1小时预警（只发送一次）
                LocalDateTime oneHourBeforeDeadline = event.getDeadline().minusHours(1);
                if (now.isAfter(oneHourBeforeDeadline) && now.isBefore(event.getDeadline())) {
                    // 检查是否已发送预警（避免重复发送）
                    if (event.getWarningNotificationSentAt() == null) {
                        String currentStatusChinese = com.jifeng.noise.util.StatusUtil.toChineseStatus(event.getStatus());
                        
                        // 发送预警通知和短信
                        if (event.getAssignee() != null) {
                            notificationService.notify(event.getAssignee(), "工单即将超时预警", 
                                "您的工单 [" + event.getCaseNumber() + "] 当前处于【" + currentStatusChinese + "】阶段，将在1小时后超时，请尽快处理！", 
                                event.getId());
                        }
                        
                        // 通知管理员
                        for (User admin : admins) {
                            notificationService.notify(admin, "工单即将超时提醒", 
                                "工单编号 [" + event.getCaseNumber() + "] 当前处于【" + currentStatusChinese + "】阶段，将在1小时后超时，请关注处理进度。", 
                                event.getId());
                        }
                        
                        // 标记已发送预警
                        event.setWarningNotificationSentAt(now);
                        noiseEventRepository.save(event);
                        
                        System.out.println("⚠️ 发送超时预警：工单 " + event.getCaseNumber() + " (当前阶段: " + currentStatusChinese + ") 将在1小时后超时");
                    }
                }
                
                // 2. 已超时，自动升级
                if (event.getDeadline().isBefore(now)) {
                    String oldStatus = event.getStatus();
                    event.setStatus("URGENT_ESCALATED");
                    noiseEventRepository.save(event);
                    
                    // Notify Superiors (Admins)
                    for (User admin : admins) {
                        notificationService.notify(admin, "工单逾期升级预警", 
                            "工单编号 [" + event.getCaseNumber() + "] 已超时未处理（原状态：" + 
                            com.jifeng.noise.util.StatusUtil.toChineseStatus(oldStatus) + "），系统已自动升级，请即刻干预！", 
                            event.getId());
                    }
                    
                    // Notify the assigned person if applicable
                    if (event.getAssignee() != null) {
                        notificationService.notify(event.getAssignee(), "工单处理超时警告", 
                            "您的工单 [" + event.getCaseNumber() + "] 已严重超时，系统已自动上报管理员，请立即处理！", 
                            event.getId());
                    }
                    
                    System.out.println("🚨 工单超时升级：" + event.getCaseNumber() + " (原状态: " + com.jifeng.noise.util.StatusUtil.toChineseStatus(oldStatus) + ")");
                }
            }
        }
    }
}
