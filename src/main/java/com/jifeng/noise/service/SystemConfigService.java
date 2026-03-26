package com.jifeng.noise.service;

import com.jifeng.noise.model.SystemConfig;
import com.jifeng.noise.model.User;
import com.jifeng.noise.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository configRepository;
    
    @Autowired
    private AuditService auditService;

    /**
     * 获取配置值
     */
    public String getConfigValue(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }

    /**
     * 获取配置值（整数）
     */
    public int getConfigValueAsInt(String key, int defaultValue) {
        try {
            String value = getConfigValue(key, String.valueOf(defaultValue));
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * 获取时限配置值（小时:分钟格式），返回总分钟数
     * 支持格式：24 或 24:30
     */
    public int getTimeLimitInMinutes(String key, int defaultHours) {
        String value = getConfigValue(key, String.valueOf(defaultHours));
        try {
            if (value.contains(":")) {
                String[] parts = value.split(":");
                int hours = Integer.parseInt(parts[0]);
                int minutes = Integer.parseInt(parts[1]);
                return hours * 60 + minutes;
            } else {
                // 只有小时数
                return Integer.parseInt(value) * 60;
            }
        } catch (Exception e) {
            System.err.println("解析时限配置失败: " + key + " = " + value);
            return defaultHours * 60;
        }
    }

    /**
     * 设置配置值
     */
    public void setConfigValue(String key, String value, String description, String category, User operator) {
        Optional<SystemConfig> existing = configRepository.findByConfigKey(key);
        
        SystemConfig config;
        if (existing.isPresent()) {
            config = existing.get();
            String oldValue = config.getConfigValue();
            config.setConfigValue(value);
            config.setDescription(description);
            config.setCategory(category);
            
            // Audit log
            auditService.log(operator.getEmail(), "UPDATE_CONFIG", "SystemConfig", config.getId(), 
                "更新配置：" + key + "，旧值：" + oldValue + "，新值：" + value);
        } else {
            config = SystemConfig.builder()
                    .configKey(key)
                    .configValue(value)
                    .description(description)
                    .category(category)
                    .build();
            
            // Audit log
            auditService.log(operator.getEmail(), "CREATE_CONFIG", "SystemConfig", null, 
                "创建配置：" + key + "，值：" + value);
        }
        
        configRepository.save(config);
    }

    /**
     * 获取分类下的所有配置
     */
    public List<SystemConfig> getConfigsByCategory(String category) {
        return configRepository.findByCategory(category);
    }

    /**
     * 获取所有配置
     */
    public List<SystemConfig> getAllConfigs() {
        return configRepository.findAll();
    }

    /**
     * 初始化默认配置
     */
    public void initializeDefaultConfigs() {
        // 噪声标准阈值（根据《中华人民共和国环境噪声污染防治法》）
        setDefaultConfig("noise.threshold.day", "55", "白天噪声标准阈值（分贝）- 6:00-22:00", "THRESHOLD");
        setDefaultConfig("noise.threshold.night", "45", "夜间噪声标准阈值（分贝）- 22:00-6:00", "THRESHOLD");
        
        // 处理时限（用于自动升级和超时提醒）- 格式：小时:分钟
        setDefaultConfig("time.limit.acceptance", "24:0", "受理时限（小时:分钟）- 从提交到受理", "TIME_LIMIT");
        setDefaultConfig("time.limit.dispatch", "2:0", "派单时限（小时:分钟）- 从受理到派单", "TIME_LIMIT");
        setDefaultConfig("time.limit.arrival", "4:0", "到场时限（小时:分钟）- 从派单到到场", "TIME_LIMIT");
        setDefaultConfig("time.limit.processing", "72:0", "处理时限（小时:分钟）- 从到场到完成整改", "TIME_LIMIT");
        
        System.out.println("系统配置初始化完成：");
        System.out.println("- 噪声标准阈值：白天55dB，夜间45dB");
        System.out.println("- 处理时限：受理24h，派单2h，到场4h，处理72h");
    }

    private void setDefaultConfig(String key, String value, String description, String category) {
        if (!configRepository.findByConfigKey(key).isPresent()) {
            SystemConfig config = SystemConfig.builder()
                    .configKey(key)
                    .configValue(value)
                    .description(description)
                    .category(category)
                    .build();
            configRepository.save(config);
        }
    }
}
