package com.demo.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成 admin123 的 BCrypt 加密密码
        String encodedPassword = encoder.encode("admin123");
        
        System.out.println("原始密码: admin123");
        System.out.println("BCrypt加密后: " + encodedPassword);
        System.out.println("\n请在数据库中执行以下SQL:");
        System.out.println("UPDATE user SET user_password = '" + encodedPassword + "' WHERE user_name = 'admin';");
        System.out.println("UPDATE user SET user_password = '" + encodedPassword + "' WHERE user_name = 'boss';");
    }
}
