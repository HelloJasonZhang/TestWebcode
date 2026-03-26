package com.jifeng.noise.service;

import com.jifeng.noise.model.Grid;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.GridRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GridService {

    @Autowired
    private GridRepository gridRepository;
    
    @Autowired
    private AuditService auditService;

    /**
     * 获取所有启用的网格
     */
    public List<Grid> getAllActiveGrids() {
        return gridRepository.findByActiveTrue();
    }

    /**
     * 获取所有网格
     */
    public List<Grid> getAllGrids() {
        return gridRepository.findAll();
    }

    /**
     * 根据ID获取网格
     */
    public Optional<Grid> getGridById(Long id) {
        return gridRepository.findById(id);
    }

    /**
     * 创建网格
     */
    public Grid createGrid(Grid grid, User operator) {
        Grid saved = gridRepository.save(grid);
        
        // 审计日志
        auditService.log(operator.getEmail(), "CREATE_GRID", "Grid", saved.getId(), 
            "创建网格：" + saved.getGridName() + " (" + saved.getGridCode() + ")");
        
        return saved;
    }

    /**
     * 更新网格
     */
    public Grid updateGrid(Long id, Grid gridData, User operator) {
        Grid grid = gridRepository.findById(id).orElseThrow();
        
        String oldInfo = grid.getGridName() + " - " + (grid.getManager() != null ? grid.getManager().getName() : "无");
        
        grid.setGridName(gridData.getGridName());
        grid.setGridCode(gridData.getGridCode());
        grid.setDescription(gridData.getDescription());
        grid.setCoverageArea(gridData.getCoverageArea());
        grid.setManager(gridData.getManager());
        grid.setActive(gridData.getActive());
        
        Grid saved = gridRepository.save(grid);
        
        String newInfo = saved.getGridName() + " - " + (saved.getManager() != null ? saved.getManager().getName() : "无");
        
        // 审计日志
        auditService.log(operator.getEmail(), "UPDATE_GRID", "Grid", saved.getId(), 
            "更新网格：" + oldInfo + " → " + newInfo);
        
        return saved;
    }

    /**
     * 删除网格
     */
    public void deleteGrid(Long id, User operator) {
        Grid grid = gridRepository.findById(id).orElseThrow();
        
        // 审计日志
        auditService.log(operator.getEmail(), "DELETE_GRID", "Grid", id, 
            "删除网格：" + grid.getGridName() + " (" + grid.getGridCode() + ")");
        
        gridRepository.deleteById(id);
    }

    /**
     * 根据地址匹配网格（简单mock版本）
     * 实际应用中可以使用地理位置匹配、关键词匹配等
     */
    public Grid matchGridByAddress(String address) {
        List<Grid> activeGrids = getAllActiveGrids();
        
        // 简单的关键词匹配
        for (Grid grid : activeGrids) {
            if (grid.getCoverageArea() != null && address.contains(grid.getCoverageArea())) {
                return grid;
            }
        }
        
        // 如果没有匹配到，返回第一个启用的网格（兜底）
        return activeGrids.isEmpty() ? null : activeGrids.get(0);
    }
}
