package com.jifeng.noise.service;

import com.jifeng.noise.model.Blacklist;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.BlacklistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlacklistService {

    @Autowired
    private BlacklistRepository blacklistRepository;
    
    @Autowired
    private AuditService auditService;

    /**
     * 检查手机号是否在黑名单中
     */
    public boolean isPhoneBlacklisted(String phone) {
        if (phone == null || phone.isEmpty()) {
            System.out.println("[黑名单检查] 手机号为空，跳过检查");
            return false;
        }
        boolean result = blacklistRepository.findByPhoneAndActiveTrue(phone)
                .map(blacklist -> {
                    boolean notExpired = isNotExpired(blacklist);
                    System.out.println("[黑名单检查] 找到手机号黑名单记录: " + phone + ", 是否有效: " + notExpired);
                    return notExpired;
                })
                .orElse(false);
        if (!result) {
            System.out.println("[黑名单检查] 手机号 " + phone + " 不在黑名单中");
        }
        return result;
    }

    /**
     * 检查邮箱是否在黑名单中
     */
    public boolean isEmailBlacklisted(String email) {
        if (email == null || email.isEmpty()) {
            System.out.println("[黑名单检查] 邮箱为空，跳过检查");
            return false;
        }
        boolean result = blacklistRepository.findByEmailAndActiveTrue(email)
                .map(blacklist -> {
                    boolean notExpired = isNotExpired(blacklist);
                    System.out.println("[黑名单检查] 找到邮箱黑名单记录: " + email + ", 是否有效: " + notExpired);
                    return notExpired;
                })
                .orElse(false);
        if (!result) {
            System.out.println("[黑名单检查] 邮箱 " + email + " 不在黑名单中");
        }
        return result;
    }

    /**
     * 添加到黑名单
     */
    public Blacklist addToBlacklist(String phone, String email, String reason, User operator, LocalDateTime expiresAt) {
        Blacklist blacklist = Blacklist.builder()
                .phone(phone)
                .email(email)
                .reason(reason)
                .createdBy(operator)
                .expiresAt(expiresAt)
                .build();
        
        Blacklist saved = blacklistRepository.save(blacklist);
        
        // Audit log
        auditService.log(operator.getEmail(), "BLACKLIST_ADD", "Blacklist", saved.getId(), 
            "添加黑名单：" + (phone != null ? phone : email) + "，原因：" + reason);
        
        return saved;
    }

    /**
     * 从黑名单移除
     */
    public void removeFromBlacklist(Long id, User operator) {
        Blacklist blacklist = blacklistRepository.findById(id).orElseThrow();
        blacklist.setActive(false);
        blacklistRepository.save(blacklist);
        
        // Audit log
        auditService.log(operator.getEmail(), "BLACKLIST_REMOVE", "Blacklist", id, 
            "移除黑名单：" + (blacklist.getPhone() != null ? blacklist.getPhone() : blacklist.getEmail()));
    }

    /**
     * 获取所有黑名单
     */
    public List<Blacklist> getAllBlacklist() {
        return blacklistRepository.findAll();
    }

    /**
     * 检查是否未过期
     */
    private boolean isNotExpired(Blacklist blacklist) {
        if (blacklist.getExpiresAt() == null) {
            System.out.println("[黑名单检查] 永久黑名单，有效");
            return true; // 永久黑名单
        }
        LocalDateTime now = LocalDateTime.now();
        boolean notExpired = blacklist.getExpiresAt().isAfter(now);
        System.out.println("[黑名单检查] 过期时间: " + blacklist.getExpiresAt() + ", 当前时间: " + now + ", 是否有效: " + notExpired);
        return notExpired;
    }
}
