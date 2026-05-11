package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Post;
import com.demo.mapper.PostFavoriteMapper;
import com.demo.service.PostFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class PostFavoriteController {
    
    @Autowired
    private PostFavoriteService postFavoriteService;

    @Autowired
    private PostFavoriteMapper postFavoriteMapper;
    
    /**
     * 切换收藏状态
     */
    @PostMapping("/post/{postId}")
    public Result<Map<String, Object>> toggleFavorite(
            @PathVariable Integer postId, 
            @RequestParam String userName) {
        try {
            boolean success = postFavoriteService.toggleFavorite(postId, userName);
            boolean isFavorited = postFavoriteService.isFavorited(postId, userName);
            int favoriteCount = postFavoriteService.getFavoriteCount(postId);
            
            Map<String, Object> data = new HashMap<>();
            data.put("isFavorited", isFavorited);
            data.put("favoriteCount", favoriteCount);
            
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查收藏状态
     */
    @GetMapping("/post/{postId}/check")
    public Result<Map<String, Object>> checkFavoriteStatus(
            @PathVariable Integer postId,
            @RequestParam String userName) {
        try {
            boolean isFavorited = postFavoriteService.isFavorited(postId, userName);
            int favoriteCount = postFavoriteService.getFavoriteCount(postId);
            Map<String, Object> data = new HashMap<>();
            data.put("isFavorited", isFavorited);
            data.put("favoriteCount", favoriteCount);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取用户收藏的帖子列表
     */
    @GetMapping("/my")
    public Result<Map<String, Object>> getMyFavorites(
            @RequestParam String userName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<Post> posts = postFavoriteMapper.getFavoritePosts(userName, offset, pageSize);
            int total = postFavoriteMapper.countByUserName(userName);
            int totalPages = (int) Math.ceil((double) total / pageSize);

            Map<String, Object> data = new HashMap<>();
            data.put("posts", posts);
            data.put("total", total);
            data.put("totalPages", totalPages);
            data.put("page", page);
            data.put("pageSize", pageSize);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取收藏列表失败：" + e.getMessage());
        }
    }
}
