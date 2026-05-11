package com.demo.mapper;

import com.demo.entity.PrivateMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PrivateMessageMapper {

    /**
     * 发送私信
     */
    int insert(PrivateMessage msg);

    /**
     * 获取两个用户之间的聊天记录（分页）
     */
    List<PrivateMessage> findConversation(@Param("user1") String user1,
                                          @Param("user2") String user2,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    /**
     * 统计两个用户之间的消息总数
     */
    int countConversation(@Param("user1") String user1, @Param("user2") String user2);

    /**
     * 获取用户的会话列表（每个会话的最新一条消息）
     */
    List<Map<String, Object>> findConversations(@Param("userName") String userName);

    /**
     * 统计未读私信数
     */
    int countUnread(@Param("receiverName") String receiverName);

    /**
     * 标记某用户发来的消息为已读
     */
    int markAsRead(@Param("senderName") String senderName, @Param("receiverName") String receiverName);
}
