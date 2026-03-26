package com.jifeng.noise.service;

import com.jifeng.noise.model.Blacklist;
import com.jifeng.noise.repository.BlacklistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlacklistServiceTest {

    @Mock
    private BlacklistRepository blacklistRepository;

    @InjectMocks
    private BlacklistService blacklistService;

    @Test
    void testIsEmailBlacklisted_True() {
        // Given
        String email = "blocked@example.com";
        Blacklist blacklist = new Blacklist();
        blacklist.setEmail(email);
        blacklist.setActive(true);
        when(blacklistRepository.findByEmailAndActiveTrue(email)).thenReturn(Optional.of(blacklist));

        // When
        boolean result = blacklistService.isEmailBlacklisted(email);

        // Then
        assertTrue(result);
        verify(blacklistRepository, times(1)).findByEmailAndActiveTrue(email);
    }

    @Test
    void testIsEmailBlacklisted_False_NotFound() {
        // Given
        String email = "clean@example.com";
        when(blacklistRepository.findByEmailAndActiveTrue(email)).thenReturn(Optional.empty());

        // When
        boolean result = blacklistService.isEmailBlacklisted(email);

        // Then
        assertFalse(result);
        verify(blacklistRepository, times(1)).findByEmailAndActiveTrue(email);
    }

    @Test
    void testIsEmailBlacklisted_False_Inactive() {
        // Given
        String email = "inactive@example.com";
        when(blacklistRepository.findByEmailAndActiveTrue(email)).thenReturn(Optional.empty());

        // When
        boolean result = blacklistService.isEmailBlacklisted(email);

        // Then
        assertFalse(result);
        verify(blacklistRepository, times(1)).findByEmailAndActiveTrue(email);
    }

    @Test
    void testIsPhoneBlacklisted_True() {
        // Given
        String phone = "13800138000";
        Blacklist blacklist = new Blacklist();
        blacklist.setPhone(phone);
        blacklist.setActive(true);
        when(blacklistRepository.findByPhoneAndActiveTrue(phone)).thenReturn(Optional.of(blacklist));

        // When
        boolean result = blacklistService.isPhoneBlacklisted(phone);

        // Then
        assertTrue(result);
        verify(blacklistRepository, times(1)).findByPhoneAndActiveTrue(phone);
    }

    @Test
    void testIsPhoneBlacklisted_False() {
        // Given
        String phone = "13900139000";
        when(blacklistRepository.findByPhoneAndActiveTrue(phone)).thenReturn(Optional.empty());

        // When
        boolean result = blacklistService.isPhoneBlacklisted(phone);

        // Then
        assertFalse(result);
        verify(blacklistRepository, times(1)).findByPhoneAndActiveTrue(phone);
    }
}
