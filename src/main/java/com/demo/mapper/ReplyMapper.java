package com.demo.mapper;

import com.demo.entity.Reply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ReplyMapper {
    /**
     * 查询帖子的回复列表
     */
    List<Reply> listRepliesByTieId(@Param("tieId") Integer tieId);
    
    /**
     * 创建回复
     */
    int createReply(Reply reply);
    
    /**
     * 删除回复（限本人）
     */
    int deleteReply(@Param("replyId") Integer replyId, @Param("userName") String userName);

    /**
     * 管理员删除回复（不限用户）
     */
    int deleteByReplyId(@Param("replyId") Integer replyId);
    
    /**
     * 更新回复点赞数
     */
    int updateLikeCount(@Param("replyId") Integer replyId, @Param("likeCount") Integer likeCount);

    /**
     * 统计回复总数
     */
    int countAll();

    /**
     * 删除帖子的所有回复
     */
    int deleteByPostId(@Param("postId") Integer postId);

    /**
     * 统计用户回复数
     */
    int countByUserName(@Param("userName") String userName);
}
