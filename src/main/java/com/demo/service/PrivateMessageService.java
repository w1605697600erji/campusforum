package com.demo.service;

import com.demo.entity.PrivateMessage;
import com.demo.mapper.PrivateMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PrivateMessageService {

    @Autowired
    private PrivateMessageMapper privateMessageMapper;

    /**
     * 发送私信
     */
    @Transactional
    public PrivateMessage sendMessage(PrivateMessage msg) {
        if (msg.getMessageType() == null || msg.getMessageType().isEmpty()) {
            msg.setMessageType("text");
        }
        if (msg.getIsRead() == null) {
            msg.setIsRead(0);
        }
        privateMessageMapper.insert(msg);
        return msg;
    }

    /**
     * 获取两个用户之间的聊天记录
     */
    public Map<String, Object> getConversation(String user1, String user2, Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }

        int offset = (page - 1) * pageSize;
        List<PrivateMessage> messages = privateMessageMapper.findConversation(user1, user2, offset, pageSize);
        int total = privateMessageMapper.countConversation(user1, user2);

        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        return result;
    }

    /**
     * 获取用户的会话列表
     */
    public List<Map<String, Object>> getConversations(String userName) {
        return privateMessageMapper.findConversations(userName);
    }

    /**
     * 统计未读私信数
     */
    public int getUnreadCount(String receiverName) {
        return privateMessageMapper.countUnread(receiverName);
    }

    /**
     * 标记某用户发来的消息为已读
     */
    @Transactional
    public int markAsRead(String senderName, String receiverName) {
        return privateMessageMapper.markAsRead(senderName, receiverName);
    }
}
