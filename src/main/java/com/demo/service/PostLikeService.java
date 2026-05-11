package com.demo.service;

import com.demo.entity.Post;
import com.demo.mapper.PostLikeMapper;
import com.demo.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeService {
    
    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PointsService pointsService;
    
    /**
     * 点赞帖子
     */
    @Transactional
    public boolean likePost(Integer tieId, String userName) {
        // 检查是否已点赞
        if (postLikeMapper.checkLiked(tieId, userName) > 0) {
            return false; // 已经点赞过
        }
        
        return postLikeMapper.likePost(tieId, userName) > 0;
    }
    
    /**
     * 取消点赞
     */
    @Transactional
    public boolean unlikePost(Integer tieId, String userName) {
        return postLikeMapper.unlikePost(tieId, userName) > 0;
    }
    
    /**
     * 切换点赞状态
     */
    @Transactional
    public boolean toggleLike(Integer tieId, String userName) {
        if (postLikeMapper.checkLiked(tieId, userName) > 0) {
            // 已点赞，取消点赞
            return postLikeMapper.unlikePost(tieId, userName) > 0;
        } else {
            // 未点赞，添加点赞
            boolean result = postLikeMapper.likePost(tieId, userName) > 0;
            if (result) {
                // 点赞成功，给帖子作者加积分
                try {
                    Post post = postMapper.getPostById(tieId);
                    if (post != null && !userName.equals(post.getUserName())) {
                        pointsService.awardPoints(post.getUserName(), 3);
                    }
                } catch (Exception e) {
                    // 积分操作失败不影响点赞
                }
            }
            return result;
        }
    }
    
    /**
     * 检查是否已点赞
     */
    public boolean isLiked(Integer tieId, String userName) {
        return postLikeMapper.checkLiked(tieId, userName) > 0;
    }
    
    /**
     * 获取帖子点赞数
     */
    public int getLikeCount(Integer tieId) {
        return postLikeMapper.countLikes(tieId);
    }
}
