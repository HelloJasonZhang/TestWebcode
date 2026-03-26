package com.jifeng.noise.util;

import java.util.HashMap;
import java.util.Map;

public class StatusUtil {
    
    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("PENDING", "待受理");
        STATUS_MAP.put("ACCEPTED", "已受理");
        STATUS_MAP.put("DISPATCHED", "已派单");
        STATUS_MAP.put("ARRIVED", "已到场");
        STATUS_MAP.put("PROCESSING", "处理中");
        STATUS_MAP.put("RECTIFYING", "整改中");
        STATUS_MAP.put("REVIEWING", "审核中");
        STATUS_MAP.put("CLOSED", "已关闭");
        
        // Current status mappings (受理-派单-到场-处理-整改-复核-结案)
        STATUS_MAP.put("ACCEPTANCE", "待受理");
        STATUS_MAP.put("DISPATCH", "待派单");
        STATUS_MAP.put("PENDING_ARRIVAL", "待到场");
        STATUS_MAP.put("PROCESSING", "处理中");
        STATUS_MAP.put("RECTIFICATION", "整改中");
        STATUS_MAP.put("REVIEW", "复核中");
        STATUS_MAP.put("URGENT_ESCALATED", "紧急升级");
    }
    
    public static String toChineseStatus(String englishStatus) {
        return STATUS_MAP.getOrDefault(englishStatus, englishStatus);
    }
}
