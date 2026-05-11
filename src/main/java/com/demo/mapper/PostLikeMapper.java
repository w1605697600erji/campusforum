package com.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostLikeMapper {
    /**
     * 点赞帖子
     */
    int likePost(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 取消点赞
     */
    int unlikePost(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 检查是否已点赞
     */
    int checkLiked(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 统计帖子点赞数
     */
    int countLikes(@Param("tieId") Integer tieId);

    /**
     * 统计用户收到的点赞总数
     */
    int countLikesByUserName(@Param("userName") String userName);
}
