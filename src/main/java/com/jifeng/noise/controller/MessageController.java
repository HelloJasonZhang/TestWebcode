package com.jifeng.noise.controller;

import com.jifeng.noise.model.Message;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @PreAuthorize("hasPermission(null, 'PAGE_MESSAGES')")
    @GetMapping
    public String listMessages(@AuthenticationPrincipal User user, Model model) {
        List<Message> messages = messageRepository.findByRecipientOrderByCreatedAtDesc(user);
        long unreadCount = messageRepository.countByRecipientAndIsReadFalse(user);
        
        model.addAttribute("messages", messages);
        model.addAttribute("unreadCount", unreadCount);
        return "messages";
    }

    @PostMapping("/{id}/read")
    @ResponseBody
    public String markAsRead(@PathVariable Long id, @AuthenticationPrincipal User user) {
        Message message = messageRepository.findById(id).orElse(null);
        if (message != null && message.getRecipient().getId().equals(user.getId())) {
            message.setRead(true);
            messageRepository.save(message);
            return "success";
        }
        return "error";
    }

    @GetMapping("/unread-count")
    @ResponseBody
    public long getUnreadCount(@AuthenticationPrincipal User user) {
        return messageRepository.countByRecipientAndIsReadFalse(user);
    }
}
