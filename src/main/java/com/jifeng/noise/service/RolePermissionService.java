package com.jifeng.noise.service;

import com.jifeng.noise.model.RolePermission;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.RolePermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RolePermissionService {

    @Autowired
    private RolePermissionRepository rolePermissionRepository;
    
    @Autowired
    private AuditService auditService;

    // 定义所有可用的权限
    public static final Map<String, String> ALL_PERMISSIONS = new LinkedHashMap<>();
    
    static {
        // 标签页访问权限
        ALL_PERMISSIONS.put("PAGE_HOME", "首页");
        ALL_PERMISSIONS.put("PAGE_REPORT", "举报噪声");
        ALL_PERMISSIONS.put("PAGE_MESSAGES", "消息中心");
        ALL_PERMISSIONS.put("PAGE_STATS", "统计看板");
        ALL_PERMISSIONS.put("PAGE_USERS", "用户管理");
        ALL_PERMISSIONS.put("PAGE_BLACKLIST", "黑名单管理");
        ALL_PERMISSIONS.put("PAGE_ROLES", "角色权限");
        ALL_PERMISSIONS.put("PAGE_CONFIG", "系统配置");
        ALL_PERMISSIONS.put("PAGE_GRIDS", "网格管理");
        ALL_PERMISSIONS.put("PAGE_AUDIT", "审计日志");
        ALL_PERMISSIONS.put("PAGE_EXPORT", "数据导出");
        
        // 事件操作权限
        ALL_PERMISSIONS.put("EVENT_PROCESS", "处理事件");
        ALL_PERMISSIONS.put("EVENT_CLOSE", "关闭事件");
    }

    /**
     * 获取角色的所有权限
     */
    public List<RolePermission> getRolePermissions(String role) {
        return rolePermissionRepository.findByRole(role);
    }

    /**
     * 检查角色是否有某个权限
     */
    public boolean hasPermission(String role, String permission) {
        boolean result = rolePermissionRepository.findByRoleAndPermission(role, permission).isPresent();
        System.out.println("数据库权限查询 - 角色: " + role + ", 权限: " + permission + ", 结果: " + result);
        return result;
    }

    /**
     * 检查用户是否有某个权限
     */
    public boolean userHasPermission(User user, String permission) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        return hasPermission(user.getRole(), permission);
    }

    /**
     * 为角色添加权限
     */
    @Transactional
    public void grantPermission(String role, String permission, User operator) {
        if (rolePermissionRepository.findByRoleAndPermission(role, permission).isPresent()) {
            return; // 已存在
        }
        
        RolePermission rp = RolePermission.builder()
                .role(role)
                .permission(permission)
                .description(ALL_PERMISSIONS.get(permission))
                .build();
        rolePermissionRepository.save(rp);
        
        // 审计日志
        auditService.log(operator.getEmail(), "GRANT_PERMISSION", "RolePermission", rp.getId(),
                "为角色 " + role + " 授予权限：" + permission);
    }

    /**
     * 移除角色的权限
     */
    @Transactional
    public void revokePermission(String role, String permission, User operator) {
        Optional<RolePermission> rp = rolePermissionRepository.findByRoleAndPermission(role, permission);
        if (rp.isPresent()) {
            rolePermissionRepository.delete(rp.get());
            
            // 审计日志
            auditService.log(operator.getEmail(), "REVOKE_PERMISSION", "RolePermission", rp.get().getId(),
                    "移除角色 " + role + " 的权限：" + permission);
        }
    }

    /**
     * 批量设置角色权限
     */
    @Transactional
    public void setRolePermissions(String role, List<String> permissions, User operator) {
        System.out.println("=== 开始更新角色权限 ===");
        System.out.println("角色: " + role);
        System.out.println("新权限列表: " + permissions);
        
        // 删除现有权限
        List<RolePermission> existing = rolePermissionRepository.findByRole(role);
        System.out.println("删除现有权限数量: " + existing.size());
        rolePermissionRepository.deleteAll(existing);
        rolePermissionRepository.flush(); // 强制刷新到数据库
        
        // 添加新权限
        for (String permission : permissions) {
            RolePermission rp = RolePermission.builder()
                    .role(role)
                    .permission(permission)
                    .description(ALL_PERMISSIONS.get(permission))
                    .build();
            rolePermissionRepository.save(rp);
            System.out.println("添加权限: " + permission);
        }
        rolePermissionRepository.flush(); // 强制刷新到数据库
        
        // 验证保存结果
        List<RolePermission> updated = rolePermissionRepository.findByRole(role);
        System.out.println("更新后权限数量: " + updated.size());
        System.out.println("=== 权限更新完成 ===");
        
        // 审计日志
        auditService.log(operator.getEmail(), "UPDATE_ROLE_PERMISSIONS", "RolePermission", null,
                "更新角色 " + role + " 的权限，共 " + permissions.size() + " 项");
    }

    /**
     * 初始化默认权限
     */
    @Transactional
    public void initializeDefaultPermissions() {
        System.out.println("=== 开始初始化角色权限 ===");
        
        // 清除所有现有权限（重新初始化）
        long existingCount = rolePermissionRepository.count();
        if (existingCount > 0) {
            System.out.println("检测到现有权限数据 " + existingCount + " 条，清除旧权限...");
            rolePermissionRepository.deleteAll();
            rolePermissionRepository.flush();
        }
        
        // 管理员 - 所有权限
        System.out.println("初始化 ADMIN 权限...");
        for (String permission : ALL_PERMISSIONS.keySet()) {
            RolePermission rp = RolePermission.builder()
                    .role("ADMIN")
                    .permission(permission)
                    .description(ALL_PERMISSIONS.get(permission))
                    .build();
            rolePermissionRepository.save(rp);
        }
        System.out.println("ADMIN: " + ALL_PERMISSIONS.size() + " 个权限");
        
        // 执法人员 - 首页、消息、看板、处理事件、关闭事件
        System.out.println("初始化 LAW_ENFORCEMENT 权限...");
        String[] lawPermissions = {
            "PAGE_HOME", "PAGE_MESSAGES", "PAGE_STATS", 
            "EVENT_PROCESS", "EVENT_CLOSE"
        };
        for (String permission : lawPermissions) {
            RolePermission rp = RolePermission.builder()
                    .role("LAW_ENFORCEMENT")
                    .permission(permission)
                    .description(ALL_PERMISSIONS.get(permission))
                    .build();
            rolePermissionRepository.save(rp);
        }
        System.out.println("LAW_ENFORCEMENT: " + lawPermissions.length + " 个权限");
        
        // 物业人员 - 首页、消息、看板、处理事件
        System.out.println("初始化 PROPERTY 权限...");
        String[] propertyPermissions = {
            "PAGE_HOME", "PAGE_MESSAGES", "PAGE_STATS", 
            "EVENT_PROCESS"
        };
        for (String permission : propertyPermissions) {
            RolePermission rp = RolePermission.builder()
                    .role("PROPERTY")
                    .permission(permission)
                    .description(ALL_PERMISSIONS.get(permission))
                    .build();
            rolePermissionRepository.save(rp);
        }
        System.out.println("PROPERTY: " + propertyPermissions.length + " 个权限");
        
        // 居民/商户 - 首页、举报、消息
        System.out.println("初始化 RESIDENT 权限...");
        String[] residentPermissions = {
            "PAGE_HOME", "PAGE_REPORT", "PAGE_MESSAGES"
        };
        for (String permission : residentPermissions) {
            RolePermission rp = RolePermission.builder()
                    .role("RESIDENT")
                    .permission(permission)
                    .description(ALL_PERMISSIONS.get(permission))
                    .build();
            rolePermissionRepository.save(rp);
        }
        System.out.println("RESIDENT: " + residentPermissions.length + " 个权限");
        
        rolePermissionRepository.flush();
        System.out.println("=== 角色权限初始化完成 ===");
    }

    /**
     * 获取所有角色
     */
    public Map<String, String> getAllRoles() {
        Map<String, String> roles = new LinkedHashMap<>();
        roles.put("ADMIN", "系统管理员");
        roles.put("LAW_ENFORCEMENT", "执法人员");
        roles.put("PROPERTY", "物业人员");
        roles.put("RESIDENT", "居民/商户");
        return roles;
    }
}
