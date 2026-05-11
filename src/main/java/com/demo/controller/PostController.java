package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Post;
import com.demo.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;
    
    /**
     * 获取帖子列表
     */
    @GetMapping
    public Result<Map<String, Object>> getPostList(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = postService.getPostList(category, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取帖子列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 搜索帖子
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> searchPosts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return Result.error("搜索关键词不能为空");
            }
            Map<String, Object> data = postService.searchPosts(keyword.trim(), category, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("搜索失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取帖子详情
     */
    @GetMapping("/{postId:\\d+}")
    public Result<Post> getPostById(@PathVariable Integer postId) {
        try {
            Post post = postService.getPostById(postId);
            if (post == null) {
                return Result.error("帖子不存在");
            }
            return Result.success(post);
        } catch (Exception e) {
            return Result.error("获取帖子详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建帖子
     */
    @PostMapping
    public Result<Post> createPost(@Valid @RequestBody Post post) {
        try {
            Post createdPost = postService.createPost(post);
            return Result.success(createdPost);
        } catch (Exception e) {
            return Result.error("创建帖子失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除帖子
     */
    @DeleteMapping("/{postId:\\d+}")
    public Result<Void> deletePost(
            @PathVariable Integer postId,
            @RequestParam String userName,
            @RequestParam(required = false) String userRole) {
        try {
            boolean success = postService.deletePost(postId, userName, userRole);
            if (success) {
                return Result.success();
            } else {
                return Result.error("删除失败，无权操作或帖子不存在");
            }
        } catch (Exception e) {
            return Result.error("删除帖子失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户的帖子
     */
    @GetMapping("/my")
    public Result<Map<String, Object>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            Map<String, Object> data = postService.getMyPosts(userName, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取帖子列表失败：" + e.getMessage());
        }
    }

    /**
     * 切换帖子置顶状态
     */
    @PutMapping("/{postId:\\d+}/pin")
    public Result<Void> togglePin(@PathVariable Integer postId) {
        try {
            postService.togglePin(postId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 切换帖子精选状态
     */
    @PutMapping("/{postId:\\d+}/featured")
    public Result<Void> toggleFeatured(@PathVariable Integer postId) {
        try {
            postService.toggleFeatured(postId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 更新帖子
     */
    @PutMapping("/{postId:\\d+}")
    public Result<Void> updatePost(
            @PathVariable Integer postId,
            @RequestBody Post post,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            postService.updatePost(postId, post, userName);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新帖子失败：" + e.getMessage());
        }
    }

    /**
     * 获取指定用户的帖子（用于个人主页展示）
     */
    @GetMapping("/user/{userName}")
    public Result<Map<String, Object>> getPostsByUserName(
            @PathVariable String userName,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = postService.getMyPosts(userName, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取帖子列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门帖子
     */
    @GetMapping("/hot")
    public Result<List<Post>> getHotPosts(
            @RequestParam(defaultValue = "5") Integer limit) {
        try {
            List<Post> posts = postService.getHotPosts(limit);
            return Result.success(posts);
        } catch (Exception e) {
            return Result.error("获取热门帖子失败：" + e.getMessage());
        }
    }
}
