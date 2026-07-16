package com.xx.server.common.util;

import cn.hutool.core.util.StrUtil;

/**
 * IP 地址工具类
 * <p>
 * 提供 IP 地址的解析、校验、转换等功能。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class IpUtils {

    private IpUtils() {
        // 工具类，禁止实例化
    }

    /** 未知 IP */
    public static final String UNKNOWN = "unknown";

    /** 本地 IPv4 */
    public static final String LOCAL_IP_V4 = "127.0.0.1";

    /** 本地 IPv6 */
    public static final String LOCAL_IP_V6 = "0:0:0:0:0:0:0:1";

    /**
     * 判断 IP 是否为内网 IP
     * <p>内网 IP 范围:
     * - 10.0.0.0 ~ 10.255.255.255
     * - 172.16.0.0 ~ 172.31.255.255
     * - 192.168.0.0 ~ 192.168.255.255
     *
     * @param ip IP 地址字符串
     * @return true=内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (StrUtil.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)
                || LOCAL_IP_V4.equals(ip) || LOCAL_IP_V6.equals(ip)) {
            return true;
        }
        try {
            byte[] addr = parseIpBytes(ip);
            if (addr == null || addr.length != 4) return false;
            int first = addr[0] & 0xFF;
            int second = addr[1] & 0xFF;
            // 10.x.x.x
            // 172.16.x.x ~ 172.31.x.x
            // 192.168.x.x
            return first == 10
                    || (first == 172 && second >= 16 && second <= 31)
                    || (first == 192 && second == 168);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 解析 IP 地址为字节数组
     */
    private static byte[] parseIpBytes(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return null;
        byte[] bytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            int val = Integer.parseInt(parts[i]);
            if (val < 0 || val > 255) return null;
            bytes[i] = (byte) val;
        }
        return bytes;
    }
}
