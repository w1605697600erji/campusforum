package com.demo.mapper;

import com.demo.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {
    
    /**
     * 创建通知
     */
    int createNotification(Notification notification);
    
    /**
     * 获取用户的通知列表
     */
    List<Notification> getUserNotifications(@Param("userName") String userName, 
                                             @Param("offset") int offset, 
                                             @Param("limit") int limit);
    
    /**
     * 统计未读通知数
     */
    int countUnreadNotifications(@Param("userName") String userName);
    
    /**
     * 标记通知为已读
     */
    int markAsRead(@Param("notificationId") Long notificationId);
    
    /**
     * 标记所有通知为已读
     */
    int markAllAsRead(@Param("userName") String userName);

    /**
     * 统计用户通知总数
     */
    int countByUserName(@Param("userName") String userName);
}
