package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.User;
import com.demo.mapper.UserMapper;
import com.demo.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsService pointsService;

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/checkin")
    public Result<Map<String, Object>> checkin(Authentication authentication) {
        try {
            String userName = authentication.getName();
            User user = userMapper.findByUserName(userName);
            if (user == null) return Result.error("用户不存在");

            LocalDate today = LocalDate.now();
            LocalDate lastCheckin = user.getLastCheckinDate() != null
                    ? user.getLastCheckinDate().toLocalDate() : null;

            if (today.equals(lastCheckin)) {
                return Result.error("今天已经签到过了");
            }

            // 计算连续签到天数
            int continuousDays = 0;
            if (lastCheckin != null && lastCheckin.plusDays(1).equals(today)) {
                continuousDays = (user.getContinuousCheckinDays() == null ? 0 : user.getContinuousCheckinDays()) + 1;
            } else {
                continuousDays = 1;
            }

            // 积分奖励：连续签到越多奖励越多
            int basePoints = 5;
            int bonusPoints = Math.min(continuousDays - 1, 5); // 最多额外5分
            int totalPoints = basePoints + bonusPoints;

            userMapper.updateCheckin(userName, continuousDays, LocalDateTime.now());
            pointsService.awardPoints(userName, totalPoints);

            Map<String, Object> data = new HashMap<>();
            data.put("points", totalPoints);
            data.put("continuousDays", continuousDays);
            data.put("totalPoints", pointsService.getUserPoints(userName));
            data.put("level", pointsService.getUserLevel(userName));
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("签到失败：" + e.getMessage());
        }
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> getCheckinStatus(Authentication authentication) {
        try {
            String userName = authentication.getName();
            User user = userMapper.findByUserName(userName);
            if (user == null) return Result.error("用户不存在");

            LocalDate today = LocalDate.now();
            LocalDate lastCheckin = user.getLastCheckinDate() != null
                    ? user.getLastCheckinDate().toLocalDate() : null;
            boolean checkedInToday = today.equals(lastCheckin);

            Map<String, Object> data = new HashMap<>();
            data.put("checkedInToday", checkedInToday);
            data.put("continuousDays", user.getContinuousCheckinDays() == null ? 0 : user.getContinuousCheckinDays());
            data.put("points", user.getPoints() == null ? 0 : user.getPoints());
            data.put("level", user.getLevel() == null ? "bronze" : user.getLevel());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
