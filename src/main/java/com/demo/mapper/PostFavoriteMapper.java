package com.demo.mapper;

import com.demo.entity.Post;
import com.demo.entity.PostFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostFavoriteMapper {
    
    /**
     * 收藏帖子
     */
    int favoritePost(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 取消收藏
     */
    int unfavoritePost(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 检查是否已收藏
     */
    int isFavorited(@Param("tieId") Integer tieId, @Param("userName") String userName);
    
    /**
     * 获取用户的收藏列表
     */
    List<PostFavorite> getUserFavorites(@Param("userName") String userName);
    
    /**
     * 统计帖子的收藏数
     */
    int countFavorites(@Param("tieId") Integer tieId);

    /**
     * 获取用户收藏的帖子列表
     */
    List<Post> getFavoritePosts(@Param("userName") String userName,
                                @Param("offset") int offset,
                                @Param("limit") int limit);

    /**
     * 统计用户收藏数
     */
    int countByUserName(@Param("userName") String userName);
}
