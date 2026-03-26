package com.jifeng.noise.controller;

import com.jifeng.noise.model.RolePermission;
import com.jifeng.noise.model.User;
import com.jifeng.noise.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/admin/roles")
@PreAuthorize("hasPermission(null, 'PAGE_ROLES')")
public class RolePermissionController {

    @Autowired
    private RolePermissionService rolePermissionService;

    @GetMapping
    public String viewRoles(Model model) {
        // 所有角色
        List<String> roles = Arrays.asList("ADMIN", "LAW_ENFORCEMENT", "PROPERTY", "RESIDENT");
        
        // 每个角色的权限
        Map<String, List<RolePermission>> rolePermissionsMap = new HashMap<>();
        for (String role : roles) {
            rolePermissionsMap.put(role, rolePermissionService.getRolePermissions(role));
        }
        
        // 所有可用权限
        Map<String, String> allPermissions = RolePermissionService.ALL_PERMISSIONS;
        
        model.addAttribute("roles", roles);
        model.addAttribute("rolePermissionsMap", rolePermissionsMap);
        model.addAttribute("allPermissions", allPermissions);
        model.addAttribute("roleNames", rolePermissionService.getAllRoles());
        
        return "role-permissions";
    }

    @PostMapping("/update")
    public String updateRolePermissions(
            @RequestParam String role,
            @RequestParam(required = false) List<String> permissions,
            @AuthenticationPrincipal User user) {
        
        if (permissions == null) {
            permissions = new ArrayList<>();
        }
        
        rolePermissionService.setRolePermissions(role, permissions, user);
        return "redirect:/admin/roles?success=true";
    }

    @PostMapping("/init")
    public String initializeDefaults(@AuthenticationPrincipal User user) {
        rolePermissionService.initializeDefaultPermissions();
        return "redirect:/admin/roles?initialized=true";
    }
}
