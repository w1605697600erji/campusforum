package com.demo.controller;

import com.demo.common.Result;
import com.demo.service.NotificationService;
import com.demo.service.PostLikeService;
import com.demo.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class PostLikeController {
    
    @Autowired
    private PostLikeService postLikeService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private PostService postService;
    
    /**
     * 切换点赞状态（点赞/取消点赞）
     */
    @PostMapping("/post/{postId}")
    public Result<Map<String, Object>> toggleLike(
            @PathVariable Integer postId, 
            @RequestParam String userName) {
        try {
            boolean success = postLikeService.toggleLike(postId, userName);
            boolean isLiked = postLikeService.isLiked(postId, userName);
            int likeCount = postLikeService.getLikeCount(postId);
            
            // 如果点赞成功，创建通知
            if (success && isLiked) {
                try {
                    var post = postService.getPostById(postId);
                    if (post != null && !post.getUserName().equals(userName)) {
                        notificationService.createNotification(
                            post.getUserName(),
                            "like",
                            "有人赞了你的帖子",
                            userName + " 赞了你的帖子：" + post.getPostTitle(),
                            postId
                        );
                    }
                } catch (Exception e) {
                    // 通知创建失败不影响点赞
                }
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("isLiked", isLiked);
            data.put("likeCount", likeCount);
            
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("点赞操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查点赞状态
     */
    @GetMapping("/post/{postId}/check")
    public Result<Map<String, Object>> checkLikeStatus(
            @PathVariable Integer postId, 
            @RequestParam String userName) {
        try {
            boolean isLiked = postLikeService.isLiked(postId, userName);
            int likeCount = postLikeService.getLikeCount(postId);
            
            Map<String, Object> data = new HashMap<>();
            data.put("isLiked", isLiked);
            data.put("likeCount", likeCount);
            
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询点赞状态失败：" + e.getMessage());
        }
    }
}
