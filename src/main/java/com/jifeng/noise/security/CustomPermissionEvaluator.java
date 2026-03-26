package com.jifeng.noise.security;

import com.jifeng.noise.model.User;
import com.jifeng.noise.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {

    @Autowired
    private RolePermissionService rolePermissionService;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("权限检查失败：用户未认证");
            return false;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            System.out.println("权限检查失败：principal 不是 User 类型");
            return false;
        }

        User user = (User) principal;
        String permissionStr = permission.toString();
        
        boolean hasPermission = rolePermissionService.userHasPermission(user, permissionStr);
        
        System.out.println("权限检查 - 用户: " + user.getEmail() + 
                          ", 角色: " + user.getRole() + 
                          ", 权限: " + permissionStr + 
                          ", 结果: " + hasPermission);
        
        return hasPermission;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasPermission(authentication, null, permission);
    }
}
