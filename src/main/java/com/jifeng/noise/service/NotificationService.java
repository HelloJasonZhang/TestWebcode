package com.jifeng.noise.service;

import com.jifeng.noise.controller.SseController;
import com.jifeng.noise.model.Message;
import com.jifeng.noise.model.Notification;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.MessageRepository;
import com.jifeng.noise.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private MessageRepository messageRepository;

    public void notify(User user, String title, String content) {
        notify(user, title, content, null);
    }

    public void notify(User user, String title, String content, Long relatedEventId) {
        if (user == null) return;

        // 1. Site Message (Old Notification)
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setContent(content);
        notificationRepository.save(notification);
        
        // 2. New Message Center
        Message message = Message.builder()
                .recipient(user)
                .title(title)
                .content(content)
                .type("SYSTEM")
                .relatedEventId(relatedEventId)
                .build();
        messageRepository.save(message);

        // 3. Mock SMS (print to console)
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    📱 MOCK SMS 短信通知                        ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        System.out.println("║ 收件人: " + user.getName() + " (" + (user.getPhone() != null ? user.getPhone() : "无手机号") + ")");
        System.out.println("║ 标题: " + title);
        System.out.println("║ 内容: " + content);
        System.out.println("║ 时间: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        
        // 4. Real-time push via SSE
        SseController.sendToUser(user.getEmail(), "notification", title + ": " + content);
    }
}
