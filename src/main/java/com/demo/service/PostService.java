package com.demo.service;

import com.demo.entity.Post;
import com.demo.mapper.PostMapper;
import com.demo.util.SensitiveWordFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private MentionService mentionService;

    @Autowired
    private TagService tagService;

    @Autowired
    private PointsService pointsService;
    
    /**
     * 获取帖子列表（分页）
     */
    public Map<String, Object> getPostList(String category, Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        int offset = (page - 1) * pageSize;
        List<Post> posts = postMapper.listPosts(category, offset, pageSize);
        int total = postMapper.countPosts(category);
        
        Map<String, Object> result = new HashMap<>();
        result.put("posts", posts);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        
        return result;
    }
    
    /**
     * 根据ID获取帖子详情
     */
    public Post getPostById(Integer postId) {
        // 更新浏览量
        postMapper.updateViewCount(postId);
        return postMapper.getPostById(postId);
    }
    
    /**
     * 创建帖子
     */
    public Post createPost(Post post) {
        // 敏感词过滤
        String content = post.getPostTitle() + " " + post.getPostContent();
        if (SensitiveWordFilter.containsSensitiveWord(content)) {
            String matchedWord = SensitiveWordFilter.getMatchedWord(content);
            throw new RuntimeException("内容包含敏感词：" + matchedWord);
        }

        // 新帖默认值
        if (post.getIsPinned() == null) post.setIsPinned(0);
        if (post.getIsFeatured() == null) post.setIsFeatured(0);
        if (post.getIsAnonymous() == null) post.setIsAnonymous(0);
        postMapper.createPost(post);

        // 处理 @提及
        try {
            mentionService.parseAndCreateMentions(post.getPostContent(), post.getPostId(), null);
        } catch (Exception e) {
            // 提及处理失败不影响发帖
        }

        // 处理标签
        try {
            if (post.getTags() != null && !post.getTags().isEmpty()) {
                tagService.setTagsForTie(post.getPostId(), post.getTags());
            }
        } catch (Exception e) {
            // 标签处理失败不影响发帖
        }

        // 发帖加积分
        try {
            pointsService.awardPoints(post.getUserName(), 5);
        } catch (Exception e) {
            // 积分操作失败不影响发帖
        }

        return post;
    }
    
    /**
     * 删除帖子
     */
    public boolean deletePost(Integer postId, String userName, String userRole) {
        Post post = postMapper.getPostById(postId);
        if (post == null) {
            return false;
        }
        
        // 仅作者或管理员可删除
        if (!post.getUserName().equals(userName) && 
            !"admin".equals(userRole) && 
            !"boss".equals(userRole)) {
            return false;
        }
        
        return postMapper.deletePost(postId) > 0;
    }
    
    /**
     * 搜索帖子（按标题和内容）
     */
    public Map<String, Object> searchPosts(String keyword, String category, Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        // 转义 SQL 通配符
        String escapedKeyword = keyword.replace("%", "\\%").replace("_", "\\_");

        int offset = (page - 1) * pageSize;
        List<Post> posts = postMapper.searchPosts(escapedKeyword, category, offset, pageSize);
        int total = postMapper.countSearchResults(escapedKeyword, category);
        
        Map<String, Object> result = new HashMap<>();
        result.put("posts", posts);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        
        return result;
    }

    /**
     * 获取热门帖子
     */
    public List<Post> getHotPosts(int limit) {
        return postMapper.findHotPosts(limit);
    }

    /**
     * 获取用户的帖子
     */
    public Map<String, Object> getMyPosts(String userName, Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }

        int offset = (page - 1) * pageSize;
        List<Post> posts = postMapper.listByUserName(userName, offset, pageSize);
        int total = postMapper.countByUserName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("posts", posts);
        result.put("total", total);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 切换帖子置顶状态
     */
    public void togglePin(Integer postId) {
        Post post = postMapper.getPostById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        int newPinned = post.getIsPinned() != null && post.getIsPinned() == 1 ? 0 : 1;
        postMapper.updatePinned(postId, newPinned);
    }

    /**
     * 切换帖子精选状态
     */
    public void toggleFeatured(Integer postId) {
        Post post = postMapper.getPostById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        int newFeatured = post.getIsFeatured() != null && post.getIsFeatured() == 1 ? 0 : 1;
        postMapper.updateFeatured(postId, newFeatured);
    }

    /**
     * 更新帖子
     */
    public void updatePost(Integer postId, Post post, String userName) {
        Post existing = postMapper.getPostById(postId);
        if (existing == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (!existing.getUserName().equals(userName)) {
            throw new RuntimeException("无权编辑此帖子");
        }
        post.setPostId(postId);
        postMapper.updatePost(post);
    }
}
