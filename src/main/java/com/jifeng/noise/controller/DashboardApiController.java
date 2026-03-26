package com.jifeng.noise.controller;

import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.model.NoiseEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
public class DashboardApiController {

    @Autowired
    private NoiseEventRepository eventRepository;

    @PreAuthorize("hasPermission(null, 'PAGE_STATS')")
    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        List<NoiseEvent> events = eventRepository.findAll();
        
        // 总数：包括所有事件（主事件和合并事件）
        long total = events.size();
        
        // 已完成：包括所有状态为CLOSED的事件（主事件和合并事件）
        long completed = events.stream().filter(e -> "CLOSED".equals(e.getStatus())).count();
        
        // 超时：排除已结案的事件
        long timeout = events.stream()
            .filter(e -> e.getDeadline() != null && 
                        e.getDeadline().isBefore(LocalDateTime.now()) && 
                        !"CLOSED".equals(e.getStatus()))
            .count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", total);
        summary.put("completedRate", total == 0 ? 0 : (completed * 100.0 / total));
        summary.put("timeoutRate", total == 0 ? 0 : (timeout * 100.0 / total));
        
        // Find highest frequency address
        String topAddress = "暂无";
        long maxCount = 0;
        Map<String, Long> addressCount = events.stream()
                .filter(e -> e.getAddress() != null)
                .collect(Collectors.groupingBy(NoiseEvent::getAddress, Collectors.counting()));
        for (Map.Entry<String, Long> entry : addressCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                topAddress = entry.getKey();
            }
        }
        
        summary.put("topAddress", topAddress);
        summary.put("topAddressCount", maxCount);

        return summary;
    }

    @PreAuthorize("hasPermission(null, 'PAGE_STATS')")
    @GetMapping("/types")
    public Map<String, Long> getTypes() {
        return eventRepository.findAll().stream()
                .filter(e -> e.getNoiseType() != null)
                .collect(Collectors.groupingBy(NoiseEvent::getNoiseType, Collectors.counting()));
    }

    @PreAuthorize("hasPermission(null, 'PAGE_STATS')")
    @GetMapping("/hours")
    public Map<Integer, Long> getHours() {
        return eventRepository.findAll().stream()
                .filter(e -> e.getCreatedAt() != null)
                .collect(Collectors.groupingBy(e -> e.getCreatedAt().getHour(), Collectors.counting()));
    }

    @PreAuthorize("hasPermission(null, 'PAGE_STATS')")
    @GetMapping("/heatmap")
    public List<Map<String, Object>> getHeatmap() {
        List<NoiseEvent> events = eventRepository.findAll();
        
        // 按地址分组统计
        Map<String, Long> addressCount = events.stream()
                .filter(e -> e.getAddress() != null && e.getLng() != null && e.getLat() != null)
                .collect(Collectors.groupingBy(NoiseEvent::getAddress, Collectors.counting()));
        
        // 如果有实际数据，使用实际数据
        if (!addressCount.isEmpty()) {
            return events.stream()
                    .filter(e -> e.getLng() != null && e.getLat() != null)
                    .collect(Collectors.groupingBy(
                        e -> e.getLng() + "," + e.getLat(), // 按经纬度分组
                        Collectors.counting()
                    ))
                    .entrySet().stream()
                    .map(entry -> {
                        String[] coords = entry.getKey().split(",");
                        Map<String, Object> point = new HashMap<>();
                        point.put("lng", Double.parseDouble(coords[0]));
                        point.put("lat", Double.parseDouble(coords[1]));
                        point.put("count", entry.getValue());
                        return point;
                    })
                    .collect(Collectors.toList());
        }
        
        // 如果没有实际数据，返回mock数据
        return List.of(
            Map.of("lng", 116.418261, "lat", 39.921984, "count", 50),
            Map.of("lng", 116.423332, "lat", 39.916532, "count", 40),
            Map.of("lng", 116.419787, "lat", 39.930658, "count", 30),
            Map.of("lng", 116.385438, "lat", 39.906146, "count", 80),
            Map.of("lng", 116.460892, "lat", 39.938501, "count", 20)
        );
    }
}
