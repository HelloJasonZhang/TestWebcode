package com.jifeng.noise.security;

import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String email = request.getParameter("email");
        User user = userRepository.findByEmail(email).orElse(null);

        System.out.println("=== 登录失败处理 ===");
        System.out.println("邮箱: " + email);
        
        if (user != null) {
            System.out.println("用户ID: " + user.getId());
            System.out.println("当前锁定状态: " + user.isLocked());
            System.out.println("失败次数: " + user.getFailedLoginAttempts());
            System.out.println("锁定截止时间: " + user.getLockoutUntil());
            
            // 检查锁定状态是否已过期
            if (user.isLocked() && user.getLockoutUntil() != null && user.getLockoutUntil().isBefore(LocalDateTime.now())) {
                // 锁定时间已过，自动解锁
                System.out.println("锁定时间已过期，自动解锁");
                user.setLocked(false);
                user.setLockoutUntil(null);
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
            }
            
            if (!user.isLocked()) {
                // 账户未锁定，累加失败次数
                int newAttempts = user.getFailedLoginAttempts() + 1;
                user.setFailedLoginAttempts(newAttempts);
                user.setLastFailedLogin(LocalDateTime.now());
                
                System.out.println("累加失败次数: " + newAttempts);
                
                if (newAttempts >= 3) {
                    user.setLocked(true);
                    LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(15);
                    user.setLockoutUntil(lockUntil);
                    System.out.println("达到3次失败，锁定账户至: " + lockUntil);
                    exception = new LockedException("Account locked for 15 minutes due to 3 failed login attempts");
                }
                userRepository.save(user);
                System.out.println("保存用户状态完成");
            } else {
                // 账户仍在锁定期内
                System.out.println("账户仍在锁定期内，拒绝登录");
                exception = new LockedException("Account is locked until " + user.getLockoutUntil());
            }
        } else {
            System.out.println("用户不存在");
        }
        
        System.out.println("===================");
        
        // 使用 URLEncoder 编码错误信息，避免中文字符问题
        String errorMessage = exception.getMessage() != null ? exception.getMessage() : "Invalid credentials";
        try {
            errorMessage = java.net.URLEncoder.encode(errorMessage, "UTF-8");
        } catch (Exception e) {
            errorMessage = "Login failed";
        }
        
        super.setDefaultFailureUrl("/login?error=" + errorMessage);
        super.onAuthenticationFailure(request, response, exception);
    }
}
