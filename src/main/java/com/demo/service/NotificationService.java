package com.demo.service;

import com.demo.entity.Notification;
import com.demo.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    /**
     * 创建通知
     */
    public void createNotification(String userName, String type, String title, 
                                   String content, Integer relatedId) {
        Notification notification = new Notification();
        notification.setUserName(userName);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(false);
        notificationMapper.createNotification(notification);
    }
    
    /**
     * 获取用户的通知列表（分页）
     */
    public Map<String, Object> getUserNotifications(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Notification> notifications = notificationMapper.getUserNotifications(userName, offset, pageSize);
        
        int total = notificationMapper.countByUserName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("notifications", notifications);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        
        return result;
    }
    
    /**
     * 获取未读通知数
     */
    public int getUnreadCount(String userName) {
        return notificationMapper.countUnreadNotifications(userName);
    }
    
    /**
     * 标记通知为已读
     */
    public void markAsRead(Long notificationId) {
        notificationMapper.markAsRead(notificationId);
    }
    
    /**
     * 标记所有通知为已读
     */
    public void markAllAsRead(String userName) {
        notificationMapper.markAllAsRead(userName);
    }
}
