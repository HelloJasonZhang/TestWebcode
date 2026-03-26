package com.jifeng.noise.controller;

import com.jifeng.noise.model.Blacklist;
import com.jifeng.noise.model.User;
import com.jifeng.noise.service.BlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin/blacklist")
@PreAuthorize("hasPermission(null, 'PAGE_BLACKLIST')")
public class BlacklistController {

    @Autowired
    private BlacklistService blacklistService;

    @GetMapping
    public String viewBlacklist(Model model) {
        List<Blacklist> blacklist = blacklistService.getAllBlacklist();
        model.addAttribute("blacklist", blacklist);
        return "blacklist";
    }

    @PostMapping("/add")
    public String addToBlacklist(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam String reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime expiresAt,
            @AuthenticationPrincipal User user) {
        
        blacklistService.addToBlacklist(phone, email, reason, user, expiresAt);
        return "redirect:/admin/blacklist?success=true";
    }

    @PostMapping("/{id}/remove")
    public String removeFromBlacklist(@PathVariable Long id, @AuthenticationPrincipal User user) {
        blacklistService.removeFromBlacklist(id, user);
        return "redirect:/admin/blacklist?removed=true";
    }
}
