package com.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReplyLikeMapper {

    int insert(@Param("replyId") Integer replyId, @Param("userName") String userName);

    int deleteByReplyAndUser(@Param("replyId") Integer replyId, @Param("userName") String userName);

    int countByReplyAndUser(@Param("replyId") Integer replyId, @Param("userName") String userName);

    int countByReply(@Param("replyId") Integer replyId);
}
