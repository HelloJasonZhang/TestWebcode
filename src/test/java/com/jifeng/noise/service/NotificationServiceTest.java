package com.jifeng.noise.service;

import com.jifeng.noise.controller.SseController;
import com.jifeng.noise.model.Message;
import com.jifeng.noise.model.Notification;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.MessageRepository;
import com.jifeng.noise.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void testNotify_WithoutEventId() {
        // Given
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("测试用户")
                .phone("13800138000")
                .build();
        String title = "测试通知";
        String content = "这是一条测试通知";

        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        notificationService.notify(user, title, content);

        // Then
        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(1)).save(notificationCaptor.capture());
        Notification savedNotification = notificationCaptor.getValue();
        assertEquals(user, savedNotification.getUser());
        assertEquals(title, savedNotification.getTitle());
        assertEquals(content, savedNotification.getContent());

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, times(1)).save(messageCaptor.capture());
        Message savedMessage = messageCaptor.getValue();
        assertEquals(user, savedMessage.getRecipient());
        assertEquals(title, savedMessage.getTitle());
        assertEquals(content, savedMessage.getContent());
        assertEquals("SYSTEM", savedMessage.getType());
        assertNull(savedMessage.getRelatedEventId());
    }

    @Test
    void testNotify_WithEventId() {
        // Given
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("测试用户")
                .build();
        String title = "事件更新";
        String content = "您的噪声投诉已被受理";
        Long eventId = 100L;

        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        notificationService.notify(user, title, content, eventId);

        // Then
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository, times(1)).save(messageCaptor.capture());
        Message savedMessage = messageCaptor.getValue();
        assertEquals(eventId, savedMessage.getRelatedEventId());
    }

    @Test
    void testNotify_WithNullUser() {
        // Given
        String title = "测试通知";
        String content = "这是一条测试通知";

        // When
        notificationService.notify(null, title, content);

        // Then
        verify(notificationRepository, never()).save(any());
        verify(messageRepository, never()).save(any());
    }
}
