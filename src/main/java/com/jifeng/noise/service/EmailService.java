package com.jifeng.noise.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // 存储验证码：email -> {code, timestamp}
    private final Map<String, VerificationCode> verificationCodes = new ConcurrentHashMap<>();
    
    // 验证码有效期：5分钟
    private static final long CODE_VALIDITY_MINUTES = 5;

    /**
     * 发送邮箱验证码
     */
    public void sendVerificationCode(String toEmail) {
        // 生成6位随机验证码
        String code = generateCode();
        
        // 存储验证码和时间戳
        verificationCodes.put(toEmail, new VerificationCode(code, System.currentTimeMillis()));
        
        // 尝试发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("霁风城市噪声平台 - 登录验证码");
            message.setText("您的登录验证码是：" + code + "\n\n验证码有效期为5分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。");
            
            mailSender.send(message);
            
            System.out.println("╔═══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    📧 邮件验证码已发送                         ║");
            System.out.println("╠═══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 收件人: " + toEmail);
            System.out.println("║ 验证码: " + code);
            System.out.println("║ 有效期: 5分钟");
            System.out.println("║ 状态: 邮件发送成功");
            System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        } catch (Exception e) {
            // 邮件发送失败，但验证码已保存，可以在控制台查看
            System.out.println("╔═══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    📧 邮件验证码（模拟模式）                    ║");
            System.out.println("╠═══════════════════════════════════════════════════════════════╣");
            System.out.println("║ 收件人: " + toEmail);
            System.out.println("║ 验证码: " + code);
            System.out.println("║ 有效期: 5分钟");
            System.out.println("║ 状态: 邮件发送失败（SMTP未配置）");
            System.out.println("║ 提示: 请在控制台查看验证码进行测试");
            System.out.println("╚═══════════════════════════════════════════════════════════════╝");
            System.err.println("邮件发送失败: " + e.getMessage());
            System.err.println("请配置正确的SMTP服务器，或使用控制台显示的验证码进行测试");
        }
    }

    /**
     * 验证邮箱验证码
     */
    public boolean verifyCode(String email, String code) {
        VerificationCode storedCode = verificationCodes.get(email);
        
        if (storedCode == null) {
            return false;
        }
        
        // 检查验证码是否过期
        long elapsedMinutes = TimeUnit.MILLISECONDS.toMinutes(
            System.currentTimeMillis() - storedCode.timestamp
        );
        
        if (elapsedMinutes > CODE_VALIDITY_MINUTES) {
            verificationCodes.remove(email);
            return false;
        }
        
        // 验证码匹配
        if (storedCode.code.equals(code)) {
            verificationCodes.remove(email); // 验证成功后删除
            return true;
        }
        
        return false;
    }

    /**
     * 生成6位随机数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    /**
     * 验证码存储类
     */
    private static class VerificationCode {
        String code;
        long timestamp;

        VerificationCode(String code, long timestamp) {
            this.code = code;
            this.timestamp = timestamp;
        }
    }
}
