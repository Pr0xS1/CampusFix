package com.pr0xs1.campusfix.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 工具
 * <p>
 * 库里的密码存 32 位小写密文，种子账号 123456 对应 e10adc3949ba59abbe56e057f20f883e。
 * <p>
 * 生产环境应该用 BCrypt（自带盐、可调难度），MD5  rainbow table 一查就出。
 * 这是练手项目，按设计文档的约定统一 MD5。
 */
public class Md5Util {

    private Md5Util() {
    }

    /** 明文转 32 位小写 MD5；入参为 null 时返回 null */
    public static String encode(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : bytes) {
                // & 0xFF 先把 byte 转成 0~255，否则负数会输出成 ffffffxx
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // JDK 必然内置 MD5，走不到这里
            throw new IllegalStateException("当前 JDK 不支持 MD5", e);
        }
    }

    /** 明文是否与已有密文匹配 */
    public static boolean matches(String raw, String encoded) {
        if (raw == null || encoded == null) {
            return false;
        }
        return encode(raw).equals(encoded);
    }
}
