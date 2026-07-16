package com.xx.server.common.util;

import cn.hutool.core.util.StrUtil;

/**
 * 敏感数据脱敏工具类
 * <p>
 * 用于日志输出、API 响应等场景的敏感信息掩码处理。
 * <p>
 * 脱敏规则:
 * <ul>
 *   <li>手机号: 138****5678 (保留前3后4)</li>
 *   <li>身份证: 3201**********1234 (保留前4后4)</li>
 *   <li>邮箱: u***@example.com (保留首字母和域名)</li>
 *   <li>银行卡: 6222 **** **** 1234 (保留前4后4)</li>
 *   <li>姓名: 张* (保留首字)</li>
 *   <li>地址: 北京市海淀区**** (保留前6字)</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class SensitiveDataUtils {

    private SensitiveDataUtils() {
        // 工具类，禁止实例化
    }

    /** 默认掩码 */
    private static final String MASK = "****";
    private static final String STAR = "*";

    /**
     * 手机号脱敏: 138****5678
     *
     * @param phone 手机号 (11位)
     * @return 脱敏后的手机号，格式不正确返回原始值
     */
    public static String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + MASK + phone.substring(7);
    }

    /**
     * 身份证号脱敏: 3201**********1234
     *
     * @param idCard 身份证号 (18位/15位)
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (StrUtil.isBlank(idCard)) return idCard;
        if (idCard.length() == 18) {
            return idCard.substring(0, 4) + "**********" + idCard.substring(14);
        }
        if (idCard.length() == 15) {
            return idCard.substring(0, 4) + "*******" + idCard.substring(11);
        }
        return idCard;
    }

    /**
     * 邮箱脱敏: u***@example.com
     *
     * @param email 邮箱地址
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) return email;
        String[] parts = email.split("@");
        if (parts.length != 2) return email;
        String name = parts[0];
        if (name.length() <= 1) {
            return STAR + "@" + parts[1];
        }
        return name.charAt(0) + "***@" + parts[1];
    }

    /**
     * 银行卡号脱敏: 6222 **** **** 1234
     *
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号
     */
    public static String maskBankCard(String bankCard) {
        if (StrUtil.isBlank(bankCard) || bankCard.length() < 8) return bankCard;
        return bankCard.substring(0, 4) + " **** **** " + bankCard.substring(bankCard.length() - 4);
    }

    /**
     * 姓名脱敏: 张* / 张三*
     *
     * @param name 姓名
     * @return 脱敏后的姓名
     */
    public static String maskName(String name) {
        if (StrUtil.isBlank(name)) return name;
        if (name.length() == 1) return STAR;
        if (name.length() == 2) return name.charAt(0) + STAR;
        // 三个字及以上: 保留首尾，中间全用*替代
        return name.charAt(0) + STAR.repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }

    /**
     * 地址脱敏: 北京市海淀区****
     * <p>保留前6个字符，其余用 **** 替代
     *
     * @param address 详细地址
     * @return 脱敏后的地址
     */
    public static String maskAddress(String address) {
        if (StrUtil.isBlank(address)) return address;
        if (address.length() <= 6) return address;
        return address.substring(0, 6) + MASK;
    }

    /**
     * 通用脱敏: 保留前后指定长度的字符
     *
     * @param str     原始字符串
     * @param keepStart 头部保留字符数
     * @param keepEnd   尾部保留字符数
     * @param maskChar  掩码字符
     * @return 脱敏后的字符串
     */
    public static String mask(String str, int keepStart, int keepEnd, char maskChar) {
        if (StrUtil.isBlank(str)) return str;
        int len = str.length();
        if (keepStart + keepEnd >= len) {
            return str;
        }
        int maskLen = len - keepStart - keepEnd;
        StringBuilder sb = new StringBuilder();
        sb.append(str, 0, keepStart);
        sb.append(String.valueOf(maskChar).repeat(maskLen));
        sb.append(str, len - keepEnd, len);
        return sb.toString();
    }
}
