package com.jifeng.noise.service;

import com.jifeng.noise.model.SystemConfig;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.SystemConfigRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemConfigServiceTest {

    @Mock
    private SystemConfigRepository systemConfigRepository;
    
    @Mock
    private AuditService auditService;

    @InjectMocks
    private SystemConfigService systemConfigService;

    @Test
    void testGetConfigValue_Exists() {
        // Given
        String key = "noise.threshold.day";
        String value = "60";
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        when(systemConfigRepository.findByConfigKey(key)).thenReturn(Optional.of(config));

        // When
        String result = systemConfigService.getConfigValue(key, "55");

        // Then
        assertEquals(value, result);
        verify(systemConfigRepository, times(1)).findByConfigKey(key);
    }

    @Test
    void testGetConfigValue_NotExists() {
        // Given
        String key = "non.existent.key";
        String defaultValue = "default";
        when(systemConfigRepository.findByConfigKey(key)).thenReturn(Optional.empty());

        // When
        String result = systemConfigService.getConfigValue(key, defaultValue);

        // Then
        assertEquals(defaultValue, result);
        verify(systemConfigRepository, times(1)).findByConfigKey(key);
    }

    @Test
    void testSetConfigValue_NewConfig() {
        // Given
        String key = "new.config.key";
        String value = "new value";
        String description = "test config";
        String category = "TEST";
        User operator = User.builder().email("admin@test.com").build();
        
        when(systemConfigRepository.findByConfigKey(key)).thenReturn(Optional.empty());
        when(systemConfigRepository.save(any(SystemConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(auditService).log(anyString(), anyString(), anyString(), any(), anyString());

        // When
        systemConfigService.setConfigValue(key, value, description, category, operator);

        // Then
        verify(systemConfigRepository, times(1)).findByConfigKey(key);
        verify(systemConfigRepository, times(1)).save(any(SystemConfig.class));
    }

    @Test
    void testSetConfigValue_UpdateExisting() {
        // Given
        String key = "existing.key";
        String oldValue = "old value";
        String newValue = "new value";
        String description = "test config";
        String category = "TEST";
        User operator = User.builder().email("admin@test.com").build();
        
        SystemConfig config = new SystemConfig();
        config.setId(1L);
        config.setConfigKey(key);
        config.setConfigValue(oldValue);
        
        when(systemConfigRepository.findByConfigKey(key)).thenReturn(Optional.of(config));
        when(systemConfigRepository.save(any(SystemConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(auditService).log(anyString(), anyString(), anyString(), any(), anyString());

        // When
        systemConfigService.setConfigValue(key, newValue, description, category, operator);

        // Then
        assertEquals(newValue, config.getConfigValue());
        verify(systemConfigRepository, times(1)).findByConfigKey(key);
        verify(systemConfigRepository, times(1)).save(config);
    }
    
    @Test
    void testGetConfigValueAsInt() {
        // Given
        String key = "test.int.key";
        String value = "100";
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        when(systemConfigRepository.findByConfigKey(key)).thenReturn(Optional.of(config));

        // When
        int result = systemConfigService.getConfigValueAsInt(key, 50);

        // Then
        assertEquals(100, result);
    }
}
