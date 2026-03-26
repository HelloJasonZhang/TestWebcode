package com.jifeng.noise.controller;

import com.jifeng.noise.aspect.AuditAspect.Auditable;
import com.jifeng.noise.model.SystemConfig;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.SystemConfigRepository;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.repository.MessageRepository;
import com.jifeng.noise.repository.BlacklistRepository;
import com.jifeng.noise.repository.AuditLogRepository;
import com.jifeng.noise.repository.NotificationRepository;
import com.jifeng.noise.service.SystemConfigService;
import com.jifeng.noise.util.DesensitizationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SystemConfigRepository systemConfigRepository;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    @Autowired
    private NoiseEventRepository noiseEventRepository;
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private BlacklistRepository blacklistRepository;
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;

    @PreAuthorize("hasPermission(null, 'PAGE_USERS')")
    @Auditable(action = "UNLOCK_USER", entityType = "User", description = "管理员解锁用户")
    @PostMapping("/users/{id}/unlock")
    public String unlockUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setLocked(false);
        user.setFailedLoginAttempts(0);
        user.setLockoutUntil(null);
        userRepository.save(user);
        return "redirect:/admin/users?unlocked=true";
    }
    
    @PreAuthorize("hasPermission(null, 'PAGE_BLACKLIST')")
    @Auditable(action = "BLACKLIST_USER", entityType = "User", description = "管理员加入黑名单")
    @PostMapping("/users/{id}/blacklist")
    public String blacklistUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setBlacklisted(true);
        userRepository.save(user);
        return "redirect:/admin/users?blacklisted=true";
    }
    
    @PreAuthorize("hasPermission(null, 'PAGE_BLACKLIST')")
    @Auditable(action = "REMOVE_BLACKLIST", entityType = "User", description = "管理员移出黑名单")
    @PostMapping("/users/{id}/unblacklist")
    public String unblacklistUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setBlacklisted(false);
        userRepository.save(user);
        return "redirect:/admin/users?unblacklisted=true";
    }

    @PreAuthorize("hasPermission(null, 'PAGE_CONFIG')")
    @GetMapping("/config")
    public String configPage(Model model) {
        List<SystemConfig> allConfigs = systemConfigService.getAllConfigs();
        
        // Group by category
        Map<String, List<SystemConfig>> configsByCategory = allConfigs.stream()
                .collect(Collectors.groupingBy(config -> 
                    config.getCategory() != null ? config.getCategory() : "OTHER"));
        
        model.addAttribute("configsByCategory", configsByCategory);
        model.addAttribute("thresholdConfigs", systemConfigService.getConfigsByCategory("THRESHOLD"));
        model.addAttribute("timeLimitConfigs", systemConfigService.getConfigsByCategory("TIME_LIMIT"));
        
        return "system-config";
    }

    @PreAuthorize("hasPermission(null, 'PAGE_CONFIG')")
    @Auditable(action = "UPDATE_CONFIG", entityType = "SystemConfig", description = "管理员更新系统配置")
    @PostMapping("/config/update")
    public String updateConfig(
            @RequestParam String key,
            @RequestParam String value,
            @RequestParam String description,
            @RequestParam String category,
            @AuthenticationPrincipal User user) {
        
        systemConfigService.setConfigValue(key, value, description, category, user);
        return "redirect:/admin/config?success=true";
    }

    @PreAuthorize("hasPermission(null, 'PAGE_CONFIG')")
    @PostMapping("/config/init")
    public String initializeDefaults(@AuthenticationPrincipal User user) {
        systemConfigService.initializeDefaultConfigs();
        return "redirect:/admin/config?initialized=true";
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @Auditable(action = "CLEAR_TEST_DATA", entityType = "System", description = "管理员清除测试数据")
    @PostMapping("/data/clear")
    public String clearTestData(@AuthenticationPrincipal User user, @org.springframework.beans.factory.annotation.Value("${upload.path:./data/uploads/}") String uploadPath) {
        // 清除噪声事件
        noiseEventRepository.deleteAll();
        
        // 清除消息
        messageRepository.deleteAll();
        
        // 清除通知
        notificationRepository.deleteAll();
        
        // 清除黑名单
        blacklistRepository.deleteAll();
        
        // 清除审计日志
        auditLogRepository.deleteAll();
        
        // 清除上传的文件
        try {
            java.nio.file.Path uploadDir = java.nio.file.Paths.get(uploadPath);
            if (java.nio.file.Files.exists(uploadDir)) {
                java.nio.file.Files.walk(uploadDir)
                    .filter(java.nio.file.Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            java.nio.file.Files.delete(path);
                            System.out.println("已删除文件: " + path);
                        } catch (Exception e) {
                            System.err.println("删除文件失败: " + path + ", 错误: " + e.getMessage());
                        }
                    });
                System.out.println("上传文件已清除");
            }
        } catch (Exception e) {
            System.err.println("清除上传文件失败: " + e.getMessage());
        }
        
        System.out.println("测试数据已清除（保留用户数据和系统配置）");
        
        return "redirect:/admin/config?cleared=true";
    }
}
