package com.demo.service;

import com.demo.entity.User;
import com.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PointsService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 给用户加积分，并自动更新等级
     */
    public void awardPoints(String userName, Integer points) {
        try {
            User user = userMapper.findByUserName(userName);
            if (user == null) {
                return;
            }

            int currentPoints = user.getPoints() == null ? 0 : user.getPoints();
            int newPoints = currentPoints + points;
            userMapper.updatePoints(userName, newPoints);

            String newLevel = calculateLevel(newPoints);
            String oldLevel = user.getLevel();
            if (newLevel != null && !newLevel.equals(oldLevel)) {
                userMapper.updateLevel(userName, newLevel);
            }
        } catch (Exception e) {
            // 积分操作失败不影响主业务
        }
    }

    /**
     * 根据积分计算等级
     */
    public String calculateLevel(int points) {
        if (points >= 500) {
            return "diamond";
        } else if (points >= 200) {
            return "gold";
        } else if (points >= 50) {
            return "silver";
        } else {
            return "bronze";
        }
    }

    /**
     * 获取用户当前积分
     */
    public Integer getUserPoints(String userName) {
        User user = userMapper.findByUserName(userName);
        if (user == null) {
            return 0;
        }
        return user.getPoints() == null ? 0 : user.getPoints();
    }

    /**
     * 获取用户当前等级
     */
    public String getUserLevel(String userName) {
        User user = userMapper.findByUserName(userName);
        if (user == null) {
            return "bronze";
        }
        return user.getLevel() == null ? "bronze" : user.getLevel();
    }
}
