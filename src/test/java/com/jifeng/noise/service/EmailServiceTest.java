package com.jifeng.noise.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "test@jifeng.local");
    }

    @Test
    void testSendVerificationCode_Success() {
        // Given
        String email = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // When
        emailService.sendVerificationCode(email);

        // Then
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void testVerifyCode_ValidCode() {
        // Given
        String email = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        emailService.sendVerificationCode(email);

        // When - 使用反射获取生成的验证码
        String code = getGeneratedCode(email);
        boolean result = emailService.verifyCode(email, code);

        // Then
        assertTrue(result);
    }

    @Test
    void testVerifyCode_InvalidCode() {
        // Given
        String email = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        emailService.sendVerificationCode(email);

        // When
        boolean result = emailService.verifyCode(email, "000000");

        // Then
        assertFalse(result);
    }

    @Test
    void testVerifyCode_EmailNotFound() {
        // When
        boolean result = emailService.verifyCode("notfound@example.com", "123456");

        // Then
        assertFalse(result);
    }

    @Test
    void testVerifyCode_ExpiredCode() throws InterruptedException {
        // Given
        String email = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        emailService.sendVerificationCode(email);
        String code = getGeneratedCode(email);

        // 修改验证码时间戳为6分钟前（超过5分钟有效期）
        setCodeTimestamp(email, System.currentTimeMillis() - 6 * 60 * 1000);

        // When
        boolean result = emailService.verifyCode(email, code);

        // Then
        assertFalse(result);
    }

    @Test
    void testVerifyCode_RemovesCodeAfterSuccess() {
        // Given
        String email = "test@example.com";
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        emailService.sendVerificationCode(email);
        String code = getGeneratedCode(email);

        // When
        boolean firstAttempt = emailService.verifyCode(email, code);
        boolean secondAttempt = emailService.verifyCode(email, code);

        // Then
        assertTrue(firstAttempt);
        assertFalse(secondAttempt); // 验证码已被删除
    }

    // 辅助方法：通过反射获取生成的验证码
    @SuppressWarnings("unchecked")
    private String getGeneratedCode(String email) {
        try {
            var field = EmailService.class.getDeclaredField("verificationCodes");
            field.setAccessible(true);
            var codes = (java.util.Map<String, Object>) field.get(emailService);
            var codeObj = codes.get(email);
            var codeField = codeObj.getClass().getDeclaredField("code");
            codeField.setAccessible(true);
            return (String) codeField.get(codeObj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 辅助方法：通过反射设置验证码时间戳
    @SuppressWarnings("unchecked")
    private void setCodeTimestamp(String email, long timestamp) {
        try {
            var field = EmailService.class.getDeclaredField("verificationCodes");
            field.setAccessible(true);
            var codes = (java.util.Map<String, Object>) field.get(emailService);
            var codeObj = codes.get(email);
            var timestampField = codeObj.getClass().getDeclaredField("timestamp");
            timestampField.setAccessible(true);
            timestampField.set(codeObj, timestamp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
