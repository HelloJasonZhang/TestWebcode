package com.jifeng.noise.controller;

import com.jifeng.noise.aspect.AuditAspect.Auditable;
import com.jifeng.noise.model.Grid;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.service.GridService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/grids")
@PreAuthorize("hasPermission(null, 'PAGE_GRIDS')")
public class GridController {

    @Autowired
    private GridService gridService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listGrids(Model model) {
        List<Grid> grids = gridService.getAllGrids();
        model.addAttribute("grids", grids);
        return "admin/grids";
    }

    @GetMapping("/new")
    public String newGridForm(Model model) {
        // 获取所有物业和执法人员作为候选负责人
        List<User> managers = userRepository.findAll().stream()
            .filter(u -> "PROPERTY".equals(u.getRole()) || "LAW_ENFORCEMENT".equals(u.getRole()))
            .toList();
        model.addAttribute("managers", managers);
        model.addAttribute("grid", new Grid());
        return "admin/grid-form";
    }

    @GetMapping("/{id}/edit")
    public String editGridForm(@PathVariable Long id, Model model) {
        Grid grid = gridService.getGridById(id).orElseThrow();
        List<User> managers = userRepository.findAll().stream()
            .filter(u -> "PROPERTY".equals(u.getRole()) || "LAW_ENFORCEMENT".equals(u.getRole()))
            .toList();
        model.addAttribute("grid", grid);
        model.addAttribute("managers", managers);
        return "admin/grid-form";
    }

    @Auditable(action = "CREATE_GRID", entityType = "Grid", description = "创建网格")
    @PostMapping
    public String createGrid(@ModelAttribute Grid grid, 
                            @RequestParam(required = false) Long managerId,
                            @AuthenticationPrincipal User user) {
        if (managerId != null) {
            User manager = userRepository.findById(managerId).orElse(null);
            grid.setManager(manager);
        }
        gridService.createGrid(grid, user);
        return "redirect:/admin/grids?created=true";
    }

    @Auditable(action = "UPDATE_GRID", entityType = "Grid", description = "更新网格")
    @PostMapping("/{id}")
    public String updateGrid(@PathVariable Long id, 
                            @ModelAttribute Grid gridData,
                            @RequestParam(required = false) Long managerId,
                            @AuthenticationPrincipal User user) {
        if (managerId != null) {
            User manager = userRepository.findById(managerId).orElse(null);
            gridData.setManager(manager);
        }
        gridService.updateGrid(id, gridData, user);
        return "redirect:/admin/grids?updated=true";
    }

    @Auditable(action = "DELETE_GRID", entityType = "Grid", description = "删除网格")
    @PostMapping("/{id}/delete")
    public String deleteGrid(@PathVariable Long id, @AuthenticationPrincipal User user) {
        gridService.deleteGrid(id, user);
        return "redirect:/admin/grids?deleted=true";
    }
}
