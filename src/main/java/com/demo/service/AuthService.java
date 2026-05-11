package com.demo.service;

import com.demo.dto.LoginRequest;
import com.demo.dto.LoginResponse;
import com.demo.dto.RegisterRequest;
import com.demo.entity.User;
import com.demo.mapper.UserMapper;
import com.demo.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, 
                      PasswordEncoder passwordEncoder,
                      AuthenticationManager authenticationManager,
                      JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 先检查账号状态
        User checkUser = userMapper.findByUserName(request.getUserName());
        if (checkUser != null && "disabled".equals(checkUser.getStatus())) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }

        // 认证用户
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUserName(), request.getUserPassword())
        );

        // 获取用户信息
        User user = userMapper.findByUserName(request.getUserName());
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getUserName(), user.getRole());

        return new LoginResponse(token, user.getUserName(), user.getRole());
    }

    /**
     * 用户注册
     */
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userMapper.countByUserName(request.getUserName()) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUserName(request.getUserName());
        user.setUserPassword(passwordEncoder.encode(request.getUserPassword()));
        user.setUserEmail(request.getUserEmail());
        user.setUserGender(request.getUserGender());
        user.setRole("user"); // 默认角色为普通用户

        userMapper.insert(user);
    }

    /**
     * 检查用户名是否存在
     */
    public boolean existsByUsername(String userName) {
        return userMapper.countByUserName(userName) > 0;
    }
}
