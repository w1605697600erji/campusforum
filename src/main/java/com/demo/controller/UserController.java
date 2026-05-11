package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.User;
import com.demo.mapper.PostLikeMapper;
import com.demo.mapper.PostMapper;
import com.demo.mapper.ReplyMapper;
import com.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户资料控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 获取用户资料
     */
    @GetMapping("/profile/{userName}")
    public Result<Map<String, Object>> getUserProfile(@PathVariable String userName) {
        try {
            User user = userMapper.findByUserName(userName);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 不返回密码
            Map<String, Object> profile = new HashMap<>();
            profile.put("userName", user.getUserName());
            profile.put("role", user.getRole());
            profile.put("createTime", user.getUserRegisterTime());
            profile.put("userEmail", user.getUserEmail());
            profile.put("userGender", user.getUserGender());
            profile.put("userBio", user.getUserBio());
            
            return Result.success(profile);
        } catch (Exception e) {
            return Result.error("获取用户资料失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户统计
     */
    @GetMapping("/stats/{userName}")
    public Result<Map<String, Object>> getUserStats(@PathVariable String userName) {
        try {
            Map<String, Object> stats = new HashMap<>();
            try { stats.put("postCount", postMapper.countByUserName(userName)); } catch (Exception e) { stats.put("postCount", 0); }
            try { stats.put("replyCount", replyMapper.countByUserName(userName)); } catch (Exception e) { stats.put("replyCount", 0); }
            try { stats.put("likeCount", postLikeMapper.countLikesByUserName(userName)); } catch (Exception e) { stats.put("likeCount", 0); }
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取用户统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    public Result<Void> updateUserProfile(@RequestBody Map<String, String> updates) {
        try {
            String userName = updates.get("userName");
            String userEmail = updates.get("userEmail");
            String userGender = updates.get("userGender");
            String userBio = updates.get("userBio");

            if (userName == null || userName.isEmpty()) {
                return Result.error("用户名不能为空");
            }

            userMapper.updateProfile(userName, userEmail, userGender, userBio);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新用户资料失败：" + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> passwordData) {
        try {
            String userName = passwordData.get("userName");
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            
            User user = userMapper.findByUserName(userName);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 验证旧密码
            if (!passwordEncoder.matches(oldPassword, user.getUserPassword())) {
                return Result.error("原密码错误");
            }
            
            // 更新新密码
            String encodedPassword = passwordEncoder.encode(newPassword);
            userMapper.updatePassword(userName, encodedPassword);
            
            return Result.success();
        } catch (Exception e) {
            return Result.error("修改密码失败：" + e.getMessage());
        }
    }
}
