package com.jifeng.noise.controller;

import com.jifeng.noise.model.AuditLog;
import com.jifeng.noise.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasPermission(null, 'PAGE_AUDIT')")
public class AuditLogController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("/audit-logs")
    public String viewAuditLogs(Model model) {
        List<AuditLog> logs = auditLogRepository.findAll();
        logs.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        model.addAttribute("logs", logs);
        return "audit-logs";
    }
}
