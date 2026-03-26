package com.jifeng.noise.controller;

import com.jifeng.noise.repository.NoiseEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private NoiseEventRepository eventRepository;

    @PreAuthorize("hasPermission(null, 'PAGE_STATS')")
    @GetMapping("/stats")
    public String dashboard(Model model) {
        long totalEvents = eventRepository.count();
        // You can add more complex queries here to calculate metrics for heatmaps, timeout rate, etc.
        model.addAttribute("totalEvents", totalEvents);
        return "dashboard";
    }
}
