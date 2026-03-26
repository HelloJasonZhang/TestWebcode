package com.jifeng.noise.util;

public class DesensitizationUtil {

    /**
     * 手机号脱敏：保留前3位和后4位
     */
    public static String desensitizePhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 邮箱脱敏：保留前2位和@后的域名
     */
    public static String desensitizeEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        if (parts[0].length() <= 2) {
            return "**@" + parts[1];
        }
        return parts[0].substring(0, 2) + "****@" + parts[1];
    }

    /**
     * 姓名脱敏：保留姓氏
     */
    public static String desensitizeName(String name) {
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
     * 地址脱敏：保留省市区，隐藏详细地址
     */
    public static String desensitizeAddress(String address) {
        if (address == null || address.length() <= 10) {
            return address;
        }
        // 简单处理：保留前10个字符
        return address.substring(0, Math.min(10, address.length())) + "****";
    }

    /**
     * 身份证脱敏：保留前6位和后4位
     */
    public static String desensitizeIdCard(String idCard) {
        if (idCard == null || idCard.length() < 10) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }
}
