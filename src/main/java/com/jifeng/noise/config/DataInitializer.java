package com.jifeng.noise.config;

import com.jifeng.noise.model.Message;
import com.jifeng.noise.model.NoiseEvent;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.MessageRepository;
import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.repository.UserRepository;
import com.jifeng.noise.service.SystemConfigService;
import com.jifeng.noise.service.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoiseEventRepository eventRepository;
    
    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    @Autowired
    private RolePermissionService rolePermissionService;

    @Override
    public void run(String... args) throws Exception {
        // Initialize system configurations
        systemConfigService.initializeDefaultConfigs();
        System.out.println("System configurations initialized successfully.");
        
        // Initialize role permissions
        rolePermissionService.initializeDefaultPermissions();
        System.out.println("Role permissions initialized successfully.");
        
        if (userRepository.count() == 0) {
            // Admin
            User admin = userRepository.save(User.builder()
                .name("系统管理员")
                .email("admin@jifeng.com")
                .password(passwordEncoder.encode("admin123"))
                .phone("13800138000")
                .role("ADMIN")
                .build());

            // Property Manager
            User property = userRepository.save(User.builder()
                .name("物业中心")
                .email("property@jifeng.com")
                .password(passwordEncoder.encode("property123"))
                .phone("13800138001")
                .role("PROPERTY")
                .build());

            // Law Enforcement
            User law = userRepository.save(User.builder()
                .name("城管执法")
                .email("law@jifeng.com")
                .password(passwordEncoder.encode("law123"))
                .phone("13800138002")
                .role("LAW_ENFORCEMENT")
                .build());

            // Default Resident
            User resident = userRepository.save(User.builder()
                .name("普通居民")
                .email("resident@jifeng.com")
                .password(passwordEncoder.encode("user123"))
                .phone("13800138003")
                .role("RESIDENT")
                .build());

            System.out.println("Default test accounts initialized successfully.");
            
            // Initialize mock noise events - COMMENTED OUT FOR PRODUCTION
            // if (eventRepository.count() == 0) {
            //     initializeMockEvents(resident, property, law);
            //     System.out.println("Mock noise events initialized successfully.");
            // }
            
            // Initialize mock messages - COMMENTED OUT FOR PRODUCTION
            // if (messageRepository.count() == 0) {
            //     initializeMockMessages(resident, property, law, admin);
            //     System.out.println("Mock messages initialized successfully.");
            // }
        }
    }
    
    private void initializeMockEvents(User reporter, User property, User law) {
        Random random = new Random();
        String[] noiseTypes = {"施工", "餐饮", "广场舞", "宠物", "交通", "其他"};
        String[] addresses = {
            "北京市朝阳区和平路时代广场",
            "北京市海淀区中关村大街科技园",
            "北京市东城区王府井大街商业区",
            "北京市西城区金融街写字楼",
            "北京市丰台区丽泽商务区",
            "北京市石景山区万达广场",
            "北京市通州区运河商务区",
            "北京市昌平区回龙观小区"
        };
        String[] statuses = {"ACCEPTANCE", "DISPATCH", "PENDING_ARRIVAL", "PROCESSING", "RECTIFICATION", "REVIEW", "CLOSED"};
        
        List<NoiseEvent> events = new ArrayList<>();
        
        for (int i = 0; i < 30; i++) {
            String noiseType = noiseTypes[random.nextInt(noiseTypes.length)];
            String address = addresses[random.nextInt(addresses.length)];
            String status = statuses[random.nextInt(statuses.length)];
            
            // Ensure all events have a valid status
            if (status == null || status.isEmpty()) {
                status = "ACCEPTANCE";
            }
            
            // Generate random coordinates around Beijing
            double baseLng = 116.4074;
            double baseLat = 39.9042;
            double lng = baseLng + (random.nextDouble() - 0.5) * 0.2;
            double lat = baseLat + (random.nextDouble() - 0.5) * 0.2;
            
            // Random time in the past 30 days
            LocalDateTime createdAt = LocalDateTime.now().minusDays(random.nextInt(30));
            int hour = random.nextInt(24);
            
            NoiseEvent event = NoiseEvent.builder()
                .caseNumber("JF-" + String.format("%08d", i + 1))
                .address(address)
                .houseNumber(random.nextInt(20) + 1 + "栋" + random.nextInt(30) + 1 + "01")
                .lng(lng)
                .lat(lat)
                .noiseType(noiseType)
                .occurrenceTime(String.format("%02d:00-%02d:00", hour, (hour + 2) % 24))
                .impactScope(random.nextInt(100) + 50 + "m 半径")
                .status(status)
                .reporter(reporter)
                .assignee(random.nextBoolean() ? property : law)
                .deadline(createdAt.plusDays(3))
                .manualDecibel(random.nextInt(40) + 60) // 60-100 dB
                .build();
            
            event.setCreatedAt(createdAt);
            event.setUpdatedAt(createdAt);
            
            events.add(event);
        }
        
        eventRepository.saveAll(events);
    }
    
    private void initializeMockMessages(User resident, User property, User law, User admin) {
        List<Message> messages = new ArrayList<>();
        Random random = new Random();
        
        // Messages for resident
        messages.add(Message.builder()
            .recipient(resident)
            .title("您的噪声投诉已受理")
            .content("您提交的噪声投诉（案件编号：JF-00000001）已被系统受理，我们将尽快安排工作人员处理。")
            .type("EVENT_UPDATE")
            .relatedEventId(1L)
            .isRead(false)
            .build());
            
        messages.add(Message.builder()
            .recipient(resident)
            .title("工作人员已派单")
            .content("您的噪声投诉（案件编号：JF-00000002）已派单给物业中心处理，请耐心等待。")
            .type("DISPATCH")
            .relatedEventId(2L)
            .isRead(false)
            .build());
            
        messages.add(Message.builder()
            .recipient(resident)
            .title("处理进度更新")
            .content("您的噪声投诉（案件编号：JF-00000003）正在处理中，工作人员已到达现场。")
            .type("PROCESSING")
            .relatedEventId(3L)
            .isRead(true)
            .build());
        
        // Messages for property
        messages.add(Message.builder()
            .recipient(property)
            .title("新的噪声投诉待处理")
            .content("您有一个新的噪声投诉需要处理（案件编号：JF-00000005），请及时查看并处理。")
            .type("DISPATCH")
            .relatedEventId(5L)
            .isRead(false)
            .build());
            
        messages.add(Message.builder()
            .recipient(property)
            .title("投诉即将超时")
            .content("案件 JF-00000008 即将超过处理时限，请尽快完成处理。")
            .type("URGENT")
            .relatedEventId(8L)
            .isRead(false)
            .build());
        
        // Messages for law enforcement
        messages.add(Message.builder()
            .recipient(law)
            .title("新的执法任务")
            .content("您有一个新的噪声执法任务（案件编号：JF-00000010），请及时处理。")
            .type("DISPATCH")
            .relatedEventId(10L)
            .isRead(false)
            .build());
        
        // System messages
        messages.add(Message.builder()
            .recipient(admin)
            .title("系统通知")
            .content("霁风噪声共治平台已成功部署，所有功能运行正常。")
            .type("SYSTEM")
            .isRead(true)
            .build());
        
        messageRepository.saveAll(messages);
    }
}
