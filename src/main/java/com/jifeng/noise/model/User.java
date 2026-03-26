package com.jifeng.noise.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String name;
    private String phone;
    private String role; // RESIDENT, MERCHANT, PROPERTY, LAW_ENFORCEMENT, ADMIN

    @Builder.Default
    private boolean blacklisted = false; // 黑名单标记
    
    @Builder.Default
    private boolean locked = false;
    @Builder.Default
    private int failedLoginAttempts = 0;
    private LocalDateTime lastFailedLogin;
    private LocalDateTime lockoutUntil;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // 如果未锁定，返回 true
        if (!locked) {
            return true;
        }
        
        // 如果已锁定，检查锁定时间是否已过期
        if (lockoutUntil != null && lockoutUntil.isBefore(LocalDateTime.now())) {
            // 锁定时间已过期，但不在这里自动解锁
            // 解锁操作由 LoginFailureHandler 或 LoginSuccessHandler 处理
            return true;
        }
        
        // 仍在锁定期内
        return false;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
