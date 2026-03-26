package com.jifeng.noise.controller;

import com.jifeng.noise.model.NoiseEvent;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.service.AuditService;
import com.jifeng.noise.service.NoiseEventService;
import com.jifeng.noise.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Controller
public class EventController {

    @org.springframework.beans.factory.annotation.Autowired
    private NoiseEventService eventService;

    @org.springframework.beans.factory.annotation.Autowired
    private NoiseEventRepository eventRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private UserRepository userRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private NotificationService notificationService;
    
    @org.springframework.beans.factory.annotation.Autowired
    private AuditService auditService;
    
    @org.springframework.beans.factory.annotation.Autowired
    private com.jifeng.noise.service.BlacklistService blacklistService;
    
    @org.springframework.beans.factory.annotation.Autowired
    private com.jifeng.noise.service.RolePermissionService rolePermissionService;
    
    @org.springframework.beans.factory.annotation.Autowired
    private com.jifeng.noise.service.GridService gridService;

    @Value("${upload.path:./data/uploads/}")
    private String UPLOAD_DIR;

    @PreAuthorize("hasPermission(null, 'PAGE_HOME')")
    @GetMapping("/")
    public String dashboard(@AuthenticationPrincipal User user, 
                          @RequestParam(required = false) String status,
                          Model model) {
        List<NoiseEvent> events;
        if ("ADMIN".equals(user.getRole())) {
            // 管理员：查看所有事件
            events = eventRepository.findAll();
        } else if ("PROPERTY".equals(user.getRole()) || "LAW_ENFORCEMENT".equals(user.getRole())) {
            // 物业和执法人员：查看分配给自己的事件
            events = eventRepository.findByAssigneeId(user.getId());
        } else {
            // 居民/商户：查看自己创建的事件 + 所有未完结的事件
            List<NoiseEvent> myEvents = eventRepository.findByReporterId(user.getId());
            List<NoiseEvent> openEvents = eventRepository.findAll().stream()
                .filter(e -> !"CLOSED".equals(e.getStatus()))
                .toList();
            
            // 合并并去重
            events = new ArrayList<>(myEvents);
            for (NoiseEvent event : openEvents) {
                if (!events.contains(event)) {
                    events.add(event);
                }
            }
        }
        
        // Filter by status if provided
        if (status != null && !status.isEmpty()) {
            events = events.stream()
                .filter(e -> status.equals(e.getStatus()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // 倒序排列（最新的在前面）
        events.sort((e1, e2) -> e2.getCreatedAt().compareTo(e1.getCreatedAt()));
        
        model.addAttribute("events", events);
        model.addAttribute("selectedStatus", status);
        return "index";
    }

    @PreAuthorize("hasPermission(null, 'PAGE_REPORT')")
    @GetMapping("/report")
    public String reportForm() {
        return "report";
    }

    @PreAuthorize("hasPermission(null, 'PAGE_REPORT')")
    @PostMapping("/report")
    public String submitReport(@AuthenticationPrincipal User user, 
                               NoiseEvent event, 
                               @RequestParam("files") MultipartFile[] files,
                               Model model) {
        
        // Check blacklist - only check email
        boolean emailBlacklisted = user.getEmail() != null && blacklistService.isEmailBlacklisted(user.getEmail());
        
        System.out.println("=== 黑名单检查 ===");
        System.out.println("用户邮箱: " + user.getEmail());
        System.out.println("邮箱黑名单: " + emailBlacklisted);
        
        if (emailBlacklisted) {
            model.addAttribute("error", "您已被列入黑名单，无法提交举报");
            return "report";
        }
        
        List<String> mediaUrls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                    Path path = Paths.get(UPLOAD_DIR + fileName);
                    Files.createDirectories(path.getParent());
                    Files.write(path, file.getBytes());
                    mediaUrls.add("/uploads/" + fileName);
                } catch (IOException e) { e.printStackTrace(); }
            }
        }
        
        event.setReporter(user);
        event.setMediaUrls(mediaUrls);
        NoiseEvent saved = eventService.createEvent(event);
        
        // Audit log
        auditService.log(user.getEmail(), "CREATE", "NoiseEvent", saved.getId(), 
            "创建噪声投诉：" + saved.getCaseNumber());
        
        String redirectUrl = "redirect:/events/" + saved.getId() + "?created=true";
        if (saved.isDuplicate()) {
            redirectUrl += "&duplicate=true";
        }
        return redirectUrl;
    }

    @PreAuthorize("hasPermission(null, 'PAGE_HOME')")
    @GetMapping("/events/{id}")
    public String eventDetail(@PathVariable Long id, @AuthenticationPrincipal User currentUser, Model model) {
        NoiseEvent event = eventRepository.findById(id).orElseThrow();
        model.addAttribute("event", event);
        model.addAttribute("currentUser", currentUser);
        
        // Add assignees list for dispatch logic if user is property/admin
        model.addAttribute("assignees", userRepository.findAll());
        
        // 根据地址推荐网格负责人
        com.jifeng.noise.model.Grid matchedGrid = gridService.matchGridByAddress(event.getAddress());
        if (matchedGrid != null && matchedGrid.getManager() != null) {
            model.addAttribute("recommendedManager", matchedGrid.getManager());
            model.addAttribute("matchedGrid", matchedGrid);
        }
        
        return "event-detail";
    }

    @PreAuthorize("hasPermission(null, 'EVENT_PROCESS')")
    @PostMapping("/events/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, @AuthenticationPrincipal User user, Model model) {
        NoiseEvent event = eventRepository.findById(id).orElseThrow();
        
        // Check if user has permission to close event
        if ("CLOSED".equals(status)) {
            if (!rolePermissionService.userHasPermission(user, "EVENT_CLOSE")) {
                model.addAttribute("error", "您没有权限关闭事件");
                model.addAttribute("event", event);
                model.addAttribute("currentUser", user);
                model.addAttribute("assignees", userRepository.findAll());
                return "event-detail";
            }
            // 记录结案操作人
            event.setClosedBy(user);
        }
        
        String oldStatus = event.getStatus();
        event.setStatus(status);
        
        // 根据新状态更新超时时间
        eventService.updateDeadlineByStatus(event);
        
        eventRepository.save(event);
        
        // 同步所有合并的子事件状态
        List<NoiseEvent> mergedEvents = eventRepository.findByParentEventId(event.getId());
        for (NoiseEvent mergedEvent : mergedEvents) {
            mergedEvent.setStatus(status);
            mergedEvent.setDeadline(event.getDeadline());
            if ("CLOSED".equals(status)) {
                mergedEvent.setClosedBy(user);
            }
            eventRepository.save(mergedEvent);
        }
        
        // Audit log
        auditService.log(user.getEmail(), "UPDATE_STATUS", "NoiseEvent", id, 
            "更新案件状态：" + oldStatus + " -> " + status + 
            (mergedEvents.isEmpty() ? "" : "，同步了 " + mergedEvents.size() + " 个合并事件"));
        
        // Notify Reporter with Chinese status
        notificationService.notify(event.getReporter(), "案件状态更新", 
            "您的工单 " + event.getCaseNumber() + " 状态已更新为：" + com.jifeng.noise.util.StatusUtil.toChineseStatus(status), id);
        
        return "redirect:/events/" + id;
    }

    @PreAuthorize("hasPermission(null, 'EVENT_PROCESS')")
    @PostMapping("/events/{id}/dispatch")
    public String dispatch(@PathVariable Long id, @RequestParam Long assigneeId, @AuthenticationPrincipal User user) {
        NoiseEvent event = eventRepository.findById(id).orElseThrow();
        User assignee = userRepository.findById(assigneeId).orElseThrow();
        event.setAssignee(assignee);
        event.setStatus("PENDING_ARRIVAL"); // 待到场
        
        // 根据新状态更新超时时间
        eventService.updateDeadlineByStatus(event);
        
        eventRepository.save(event);
        
        // 同步所有合并的子事件
        List<NoiseEvent> mergedEvents = eventRepository.findByParentEventId(event.getId());
        for (NoiseEvent mergedEvent : mergedEvents) {
            mergedEvent.setAssignee(assignee);
            mergedEvent.setStatus("PENDING_ARRIVAL");
            mergedEvent.setDeadline(event.getDeadline());
            eventRepository.save(mergedEvent);
        }
        
        // Audit log
        auditService.log(user.getEmail(), "DISPATCH", "NoiseEvent", id, 
            "派单给：" + assignee.getName() + " (" + assignee.getEmail() + ")" +
            (mergedEvents.isEmpty() ? "" : "，同步了 " + mergedEvents.size() + " 个合并事件"));
        
        // Notify Assignee
        notificationService.notify(assignee, "新派单通知", "您收到新的噪声处置工单 " + event.getCaseNumber() + "，请尽快前往现场。", id);
        // Notify Reporter
        notificationService.notify(event.getReporter(), "案件已派单", "您的工单 " + event.getCaseNumber() + " 已指派给现场人员处理。", id);

        return "redirect:/events/" + id;
    }

    @PreAuthorize("hasPermission(null, 'EVENT_PROCESS')")
    @PostMapping("/events/{id}/rectify")
    public String rectify(@PathVariable Long id, 
                          @RequestParam String disposalRecord,
                          @RequestParam String rectificationRequirement,
                          @RequestParam String reviewTime) {
        NoiseEvent event = eventRepository.findById(id).orElseThrow();
        event.setDisposalRecord(disposalRecord);
        event.setRectificationRequirement(rectificationRequirement);
        if (reviewTime != null && !reviewTime.isEmpty()) {
            event.setPlannedReviewTime(java.time.LocalDateTime.parse(reviewTime));
        }
        event.setStatus("RECTIFICATION");
        
        // 根据新状态更新超时时间
        eventService.updateDeadlineByStatus(event);
        
        eventRepository.save(event);
        
        // 同步所有合并的子事件
        List<NoiseEvent> mergedEvents = eventRepository.findByParentEventId(event.getId());
        for (NoiseEvent mergedEvent : mergedEvents) {
            mergedEvent.setDisposalRecord(disposalRecord);
            mergedEvent.setRectificationRequirement(rectificationRequirement);
            mergedEvent.setPlannedReviewTime(event.getPlannedReviewTime());
            mergedEvent.setStatus("RECTIFICATION");
            mergedEvent.setDeadline(event.getDeadline());
            eventRepository.save(mergedEvent);
        }
        
        // Notify Reporter
        notificationService.notify(event.getReporter(), "整改通知已下达", "针对您的工单 " + event.getCaseNumber() + " 已下达整改要求，预计复核时间：" + reviewTime, id);

        return "redirect:/events/" + id;
    }
    
    @PreAuthorize("hasPermission(null, 'PAGE_HOME')")
    @PostMapping("/events/{id}/cosign")
    public String cosignEvent(@PathVariable Long id,
                              @RequestParam(required = false) String comment,
                              @RequestParam(required = false) String anonymous,
                              @RequestParam(required = false) MultipartFile file,
                              @AuthenticationPrincipal User user) {
        NoiseEvent event = eventRepository.findById(id).orElseThrow();
        
        // checkbox未勾选时，anonymous参数为null；勾选时为"true"
        boolean isAnonymous = "true".equals(anonymous);
        String reporterName = isAnonymous ? "匿名邻居" : user.getName();
        String cosignText = "[" + reporterName + " 联署]: " + (comment != null ? comment : "遭受同类噪音困扰。");
        
        event.getCosignRecords().add(cosignText);
        
        if (file != null && !file.isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_cosign_" + file.getOriginalFilename();
                Path path = Paths.get(UPLOAD_DIR + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, file.getBytes());
                event.getMediaUrls().add("/uploads/" + fileName);
            } catch (IOException e) { e.printStackTrace(); }
        }
        
        eventRepository.save(event);
        return "redirect:/events/" + id + "?cosignSuccess=true";
    }
}
