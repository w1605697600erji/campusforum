package com.demo.service;

import com.demo.entity.Post;
import com.demo.mapper.PostFavoriteMapper;
import com.demo.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostFavoriteService {

    @Autowired
    private PostFavoriteMapper postFavoriteMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PointsService pointsService;

    /**
     * 切换收藏状态
     */
    @Transactional
    public boolean toggleFavorite(Integer tieId, String userName) {
        if (isFavorited(tieId, userName)) {
            return postFavoriteMapper.unfavoritePost(tieId, userName) > 0;
        } else {
            boolean result = postFavoriteMapper.favoritePost(tieId, userName) > 0;
            if (result) {
                // 收藏成功，给帖子作者加积分
                try {
                    Post post = postMapper.getPostById(tieId);
                    if (post != null && !userName.equals(post.getUserName())) {
                        pointsService.awardPoints(post.getUserName(), 2);
                    }
                } catch (Exception e) {
                    // 积分操作失败不影响收藏
                }
            }
            return result;
        }
    }
    
    /**
     * 检查是否已收藏
     */
    public boolean isFavorited(Integer tieId, String userName) {
        return postFavoriteMapper.isFavorited(tieId, userName) > 0;
    }
    
    /**
     * 获取收藏数
     */
    public int getFavoriteCount(Integer tieId) {
        return postFavoriteMapper.countFavorites(tieId);
    }
}
