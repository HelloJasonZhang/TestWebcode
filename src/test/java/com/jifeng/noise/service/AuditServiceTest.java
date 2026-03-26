package com.jifeng.noise.service;

import com.jifeng.noise.model.AuditLog;
import com.jifeng.noise.repository.AuditLogRepository;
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
class AuditServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditService auditService;

    @Test
    void testLog_Success() {
        // Given
        String username = "admin@jifeng.com";
        String action = "CREATE_USER";
        String entityType = "User";
        Long entityId = 1L;
        String description = "创建用户测试";

        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        auditService.log(username, action, entityType, entityId, description);

        // Then
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());

        AuditLog savedLog = captor.getValue();
        assertEquals(username, savedLog.getUsername());
        assertEquals(action, savedLog.getAction());
        assertEquals(entityType, savedLog.getEntityType());
        assertEquals(entityId, savedLog.getEntityId());
        assertEquals(description, savedLog.getDescription());
        assertNotNull(savedLog.getCreatedAt());
    }

    @Test
    void testLog_WithNullEntityId() {
        // Given
        String username = "admin@jifeng.com";
        String action = "SYSTEM_CONFIG";
        String entityType = "Config";
        String description = "修改系统配置";

        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        auditService.log(username, action, entityType, null, description);

        // Then
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(captor.capture());

        AuditLog savedLog = captor.getValue();
        assertNull(savedLog.getEntityId());
    }
}
