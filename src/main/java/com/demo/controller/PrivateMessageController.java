package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.PrivateMessage;
import com.demo.service.PrivateMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class PrivateMessageController {

    @Autowired
    private PrivateMessageService privateMessageService;

    /**
     * 获取当前用户的会话列表
     */
    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> getConversations(Authentication authentication) {
        try {
            String userName = authentication.getName();
            List<Map<String, Object>> conversations = privateMessageService.getConversations(userName);
            return Result.success(conversations);
        } catch (Exception e) {
            return Result.error("获取会话列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取与指定用户的聊天记录
     */
    @GetMapping("/conversation/{userName}")
    public Result<Map<String, Object>> getConversation(
            @PathVariable String userName,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {
        try {
            String currentUser = authentication.getName();
            Map<String, Object> data = privateMessageService.getConversation(currentUser, userName, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取聊天记录失败：" + e.getMessage());
        }
    }

    /**
     * 发送私信
     */
    @PostMapping
    public Result<PrivateMessage> sendMessage(@RequestBody PrivateMessage msg, Authentication authentication) {
        try {
            String senderName = authentication.getName();
            msg.setSenderName(senderName);

            if (msg.getReceiverName() == null || msg.getReceiverName().isEmpty()) {
                return Result.error("接收人不能为空");
            }
            if (msg.getMessageContent() == null || msg.getMessageContent().trim().isEmpty()) {
                return Result.error("消息内容不能为空");
            }
            if (msg.getReceiverName().equals(senderName)) {
                return Result.error("不能给自己发送私信");
            }

            PrivateMessage sent = privateMessageService.sendMessage(msg);
            return Result.success(sent);
        } catch (Exception e) {
            return Result.error("发送私信失败：" + e.getMessage());
        }
    }

    /**
     * 标记某用户发来的消息为已读
     */
    @PutMapping("/{senderName}/read")
    public Result<Void> markAsRead(@PathVariable String senderName, Authentication authentication) {
        try {
            String receiverName = authentication.getName();
            privateMessageService.markAsRead(senderName, receiverName);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读私信数
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(Authentication authentication) {
        try {
            String userName = authentication.getName();
            int count = privateMessageService.getUnreadCount(userName);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("获取未读数失败：" + e.getMessage());
        }
    }
}
