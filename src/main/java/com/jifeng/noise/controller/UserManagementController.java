package com.jifeng.noise.controller;

import com.jifeng.noise.aspect.AuditAspect.Auditable;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasPermission(null, 'PAGE_USERS')")
public class UserManagementController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuditService auditService;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin/user-management";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    @GetMapping("/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id).orElseThrow();
        model.addAttribute("user", user);
        return "admin/user-form";
    }

    @Auditable(action = "CREATE_USER", entityType = "User", description = "创建用户")
    @PostMapping
    public String createUser(@ModelAttribute User user, 
                            @RequestParam String password,
                            @AuthenticationPrincipal User operator) {
        // 加密密码
        user.setPassword(passwordEncoder.encode(password));
        User saved = userRepository.save(user);
        
        // 审计日志
        auditService.log(operator.getEmail(), "CREATE_USER", "User", saved.getId(), 
            "创建用户：" + saved.getName() + " (" + saved.getEmail() + ")");
        
        return "redirect:/admin/users?created=true";
    }

    @Auditable(action = "UPDATE_USER", entityType = "User", description = "更新用户")
    @PostMapping("/{id}")
    public String updateUser(@PathVariable Long id, 
                            @ModelAttribute User userData,
                            @RequestParam(required = false) String password,
                            @AuthenticationPrincipal User operator) {
        User user = userRepository.findById(id).orElseThrow();
        
        String oldInfo = user.getName() + " - " + user.getRole();
        
        user.setName(userData.getName());
        user.setEmail(userData.getEmail());
        user.setPhone(userData.getPhone());
        user.setRole(userData.getRole());
        
        // 如果提供了新密码，则更新密码
        if (password != null && !password.trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        
        User saved = userRepository.save(user);
        
        String newInfo = saved.getName() + " - " + saved.getRole();
        
        // 审计日志
        auditService.log(operator.getEmail(), "UPDATE_USER", "User", saved.getId(), 
            "更新用户：" + oldInfo + " → " + newInfo);
        
        return "redirect:/admin/users?updated=true";
    }

    @Auditable(action = "DELETE_USER", entityType = "User", description = "删除用户")
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id, @AuthenticationPrincipal User operator) {
        User user = userRepository.findById(id).orElseThrow();
        
        // 不允许删除自己
        if (user.getId().equals(operator.getId())) {
            return "redirect:/admin/users?error=cannot_delete_self";
        }
        
        // 审计日志
        auditService.log(operator.getEmail(), "DELETE_USER", "User", id, 
            "删除用户：" + user.getName() + " (" + user.getEmail() + ")");
        
        userRepository.deleteById(id);
        return "redirect:/admin/users?deleted=true";
    }
}
