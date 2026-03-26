package com.jifeng.noise.controller;

import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.service.BlacklistService;
import com.jifeng.noise.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private BlacklistService blacklistService;
    
    @Autowired
    private EmailService emailService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * 发送登录邮箱验证码
     */
    @PostMapping("/login/send-code")
    @ResponseBody
    public String sendLoginVerificationCode(@RequestParam String email) {
        try {
            // 检查用户是否存在
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return "email_not_found";
            }
            
            // 发送验证码
            emailService.sendVerificationCode(email);
            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    /**
     * 发送注册邮箱验证码
     */
    @PostMapping("/register/send-code")
    @ResponseBody
    public String sendRegisterVerificationCode(@RequestParam String email) {
        try {
            // 检查邮箱是否已注册
            if (userRepository.findByEmail(email).isPresent()) {
                return "email_exists";
            }
            
            // 检查黑名单
            if (blacklistService.isEmailBlacklisted(email)) {
                return "email_blacklisted";
            }
            
            // 发送验证码
            emailService.sendVerificationCode(email);
            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    @PostMapping("/login/email-mock")
    public String mockEmailLogin(@RequestParam String email, @RequestParam String code, HttpServletRequest request) {
        // 验证验证码
        if (!emailService.verifyCode(email, code)) {
            return "redirect:/login?error=code_error";
        }
        
        // Find user by email
        UserDetails userDetails = null;
        try {
            userDetails = userDetailsService.loadUserByUsername(email);
        } catch (Exception e) {
             return "redirect:/login?error=email_not_found";
        }
        
        // Unlock user if locked (email verification overrides lockout)
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && user.isLocked()) {
            user.setLocked(false);
            user.setFailedLoginAttempts(0);
            user.setLockoutUntil(null);
            userRepository.save(user);
        }

        // Authenticate
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(User user, 
                              @RequestParam String confirmPassword,
                              @RequestParam String code,
                              Model model) {
        // 验证邮箱验证码
        if (!emailService.verifyCode(user.getEmail(), code)) {
            model.addAttribute("error", "验证码错误或已过期");
            model.addAttribute("user", user);
            return "register";
        }
        
        // Check blacklist - only check email
        if (blacklistService.isEmailBlacklisted(user.getEmail())) {
            model.addAttribute("error", "该邮箱已被列入黑名单，无法注册");
            model.addAttribute("user", user);
            return "register";
        }
        
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "密码不匹配");
            model.addAttribute("user", user);
            return "register";
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "该邮箱已注册");
            model.addAttribute("user", user);
            return "register";
        }
        
        // Set default role as RESIDENT
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("RESIDENT");
        userRepository.save(user);
        
        return "redirect:/login?success";
    }
}
