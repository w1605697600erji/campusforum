package com.demo.config;

import com.demo.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    public DataInitializer(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void run(String... args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 修复管理员密码
        fixPassword(userMapper, encoder, "admin", "admin123");
        fixPassword(userMapper, encoder, "boss", "boss123");

        // 修复测试用户密码（统一 123456）
        String[] testUsers = {"zhangsan", "lisi", "wangwu", "zhaoliu", "sunqi", "zhouba"};
        for (String user : testUsers) {
            fixPassword(userMapper, encoder, user, "123456");
        }
    }

    private void fixPassword(UserMapper userMapper, BCryptPasswordEncoder encoder, String userName, String rawPassword) {
        var user = userMapper.findByUserName(userName);
        if (user != null && !encoder.matches(rawPassword, user.getUserPassword())) {
            userMapper.updatePassword(userName, encoder.encode(rawPassword));
            System.out.println("[DataInitializer] 已修复用户 " + userName + " 的密码");
        }
    }
}
