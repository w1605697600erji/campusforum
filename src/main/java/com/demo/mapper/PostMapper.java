package com.demo.mapper;

import com.demo.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface PostMapper {
    /**
     * 查询所有帖子（分页）
     */
    List<Post> listPosts(@Param("category") String category, 
                         @Param("offset") Integer offset, 
                         @Param("limit") Integer limit);
    
    /**
     * 根据ID查询帖子
     */
    Post getPostById(@Param("postId") Integer postId);
    
    /**
     * 创建帖子
     */
    int createPost(Post post);
    
    /**
     * 更新帖子浏览量
     */
    int updateViewCount(@Param("postId") Integer postId);
    
    /**
     * 统计帖子总数
     */
    int countPosts(@Param("category") String category);
    
    /**
     * 删除帖子
     */
    int deletePost(@Param("postId") Integer postId);
    
    /**
     * 搜索帖子（按标题和内容）
     */
    List<Post> searchPosts(@Param("keyword") String keyword,
                           @Param("category") String category,
                           @Param("offset") Integer offset,
                           @Param("limit") Integer limit);
    
    /**
     * 统计搜索结果总数
     */
    int countSearchResults(@Param("keyword") String keyword,
                           @Param("category") String category);

    /**
     * 统计今日帖子数
     */
    int countToday();

    /**
     * 按用户名查询帖子
     */
    List<Post> listByUserName(@Param("userName") String userName,
                              @Param("offset") Integer offset,
                              @Param("limit") Integer limit);

    /**
     * 统计用户帖子数
     */
    int countByUserName(@Param("userName") String userName);

    /**
     * 更新帖子
     */
    int updatePost(Post post);

    /**
     * 获取发帖最多的用户
     */
    List<Map<String, Object>> findTopPosters(@Param("limit") int limit);

    /**
     * 更新帖子置顶状态
     */
    int updatePinned(@Param("postId") Integer postId, @Param("isPinned") Integer isPinned);

    /**
     * 更新帖子精选状态
     */
    int updateFeatured(@Param("postId") Integer postId, @Param("isFeatured") Integer isFeatured);

    /**
     * 获取热门帖子（按热度排序）
     */
    List<Post> findHotPosts(@Param("limit") int limit);
}
