package com.demo.controller;

import com.demo.common.Result;
import com.demo.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * 获取用户的通知列表
     */
    @GetMapping
    public Result<Map<String, Object>> getNotifications(
            @RequestParam String userName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        try {
            Map<String, Object> data = notificationService.getUserNotifications(userName, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取通知失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取未读通知数
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(@RequestParam String userName) {
        try {
            int count = notificationService.getUnreadCount(userName);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("获取未读数失败：" + e.getMessage());
        }
    }
    
    /**
     * 标记通知为已读
     */
    @PutMapping("/{notificationId}/read")
    public Result<Void> markAsRead(@PathVariable Long notificationId) {
        try {
            notificationService.markAsRead(notificationId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 标记所有通知为已读
     */
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestParam String userName) {
        try {
            notificationService.markAllAsRead(userName);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}
