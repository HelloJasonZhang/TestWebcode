package com.jifeng.noise.util;

public class MaskUtil {
    
    /**
     * 手机号脱敏：138****5678
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    /**
     * 邮箱脱敏：abc***@example.com
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        if (parts[0].length() <= 3) {
            return parts[0].charAt(0) + "***@" + parts[1];
        }
        return parts[0].substring(0, 3) + "***@" + parts[1];
    }
    
    /**
     * 姓名脱敏：张*、李**
     */
    public static String maskName(String name) {
        if (name == null || name.length() == 0) {
            return name;
        }
        if (name.length() == 1) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }
    
    /**
     * 地址脱敏：保留前面部分，隐藏详细门牌号
     */
    public static String maskAddress(String address) {
        if (address == null || address.length() <= 10) {
            return address;
        }
        // 保留前10个字符，后面用***代替
        return address.substring(0, Math.min(10, address.length())) + "***";
    }
    
    /**
     * 身份证号脱敏：110***********1234
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 18) {
            return idCard;
        }
        return idCard.substring(0, 3) + "***********" + idCard.substring(14);
    }
}
