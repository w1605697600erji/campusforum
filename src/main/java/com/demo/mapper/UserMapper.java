package com.demo.mapper;

import com.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     */
    User findByUserName(@Param("userName") String userName);

    /**
     * 插入新用户
     */
    int insert(User user);

    /**
     * 检查用户名是否存在
     */
    int countByUserName(@Param("userName") String userName);

    /**
     * 更新密码
     */
    int updatePassword(@Param("userName") String userName, @Param("password") String password);

    /**
     * 查询所有用户
     */
    List<User> findAll();

    /**
     * 统计用户总数
     */
    int countAll();

    /**
     * 更新用户状态
     */
    int updateStatus(@Param("userName") String userName, @Param("status") String status);

    /**
     * 删除用户
     */
    int deleteByUserName(@Param("userName") String userName);

    /**
     * 更新用户资料
     */
    int updateProfile(@Param("userName") String userName, @Param("userEmail") String userEmail, @Param("userGender") String userGender, @Param("userBio") String userBio);

    /**
     * 更新用户积分
     */
    int updatePoints(@Param("userName") String userName, @Param("points") Integer points);

    /**
     * 更新用户等级
     */
    int updateLevel(@Param("userName") String userName, @Param("level") String level);

    /**
     * 更新签到信息
     */
    int updateCheckin(@Param("userName") String userName,
                      @Param("continuousDays") Integer continuousDays,
                      @Param("lastCheckinDate") LocalDateTime lastCheckinDate);
}
