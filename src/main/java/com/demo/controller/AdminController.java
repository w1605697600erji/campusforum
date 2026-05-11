package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.*;
import com.demo.mapper.*;
import com.demo.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private PostService postService;

    @Autowired
    private CampusEventService campusEventService;

    @Autowired
    private LostFoundService lostFoundService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CampusNewsService campusNewsService;

    @Autowired
    private CampusEventMapper campusEventMapper;

    @Autowired
    private LostFoundMapper lostFoundMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CampusNewsMapper campusNewsMapper;

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        try {
            List<User> users = userMapper.findAll();
            users.forEach(u -> u.setUserPassword(null));
            return Result.success(users);
        } catch (Exception e) {
            return Result.error("获取用户列表失败：" + e.getMessage());
        }
    }

    @PutMapping("/users/{userName}/status")
    public Result<Void> updateUserStatus(
            @PathVariable String userName,
            @RequestParam String status) {
        try {
            userMapper.updateStatus(userName, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/users/{userName}")
    public Result<Void> deleteUser(@PathVariable String userName) {
        try {
            userMapper.deleteByUserName(userName);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    // ==================== 回复管理 ====================

    @DeleteMapping("/replies/{replyId}")
    public Result<Void> adminDeleteReply(@PathVariable Integer replyId) {
        try {
            replyMapper.deleteByReplyId(replyId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除回复失败：" + e.getMessage());
        }
    }

    // ==================== 帖子管理 ====================

    @GetMapping("/posts")
    public Result<Map<String, Object>> getAllPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        try {
            Map<String, Object> data = postService.getPostList(null, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取帖子列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/posts/{postId}")
    public Result<Void> deletePost(@PathVariable Integer postId) {
        try {
            replyMapper.deleteByPostId(postId);
            postMapper.deletePost(postId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    // ==================== 活动管理 ====================

    @GetMapping("/events")
    public Result<Map<String, Object>> getAllEvents(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            return Result.success(campusEventService.getEventList(status, page, pageSize));
        } catch (Exception e) {
            return Result.error("获取活动列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/events/{eventId}")
    public Result<Void> deleteEvent(@PathVariable Integer eventId) {
        try {
            campusEventService.deleteEvent(eventId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除活动失败：" + e.getMessage());
        }
    }

    @PutMapping("/events/{eventId}/status")
    public Result<Void> updateEventStatus(@PathVariable Integer eventId, @RequestParam String status) {
        try {
            CampusEvent event = new CampusEvent();
            event.setEventId(eventId);
            event.setStatus(status);
            campusEventService.updateEvent(event);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }

    // ==================== 失物招领管理 ====================

    @GetMapping("/lost-found")
    public Result<Map<String, Object>> getAllLostFound(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            return Result.success(lostFoundService.getItemList(type, page, pageSize));
        } catch (Exception e) {
            return Result.error("获取列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/lost-found/{id}")
    public Result<Void> deleteLostFound(@PathVariable Integer id) {
        try {
            lostFoundService.deleteItem(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    // ==================== 商品管理 ====================

    @GetMapping("/products")
    public Result<Map<String, Object>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize) {
        try {
            return Result.success(productService.getProductList(category, page, pageSize));
        } catch (Exception e) {
            return Result.error("获取商品列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/products/{productId}")
    public Result<Void> deleteProduct(@PathVariable Integer productId) {
        try {
            productService.deleteProduct(productId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除商品失败：" + e.getMessage());
        }
    }

    // ==================== 资讯管理 ====================

    @GetMapping("/news")
    public Result<Map<String, Object>> getAllNews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            return Result.success(campusNewsService.getAllNews(page, pageSize));
        } catch (Exception e) {
            return Result.error("获取资讯列表失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/news/{newsId}")
    public Result<Void> deleteNews(@PathVariable Integer newsId) {
        try {
            campusNewsService.deleteNews(newsId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除资讯失败：" + e.getMessage());
        }
    }

    @PutMapping("/news/{newsId}/publish")
    public Result<Void> togglePublish(@PathVariable Integer newsId) {
        try {
            CampusNews news = campusNewsMapper.findById(newsId);
            if (news == null) return Result.error("资讯不存在");
            news.setIsPublished(news.getIsPublished() != null && news.getIsPublished() == 1 ? 0 : 1);
            campusNewsService.updateNews(news);
            return Result.success();
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    // ==================== 统计 ====================

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", userMapper.countAll());
            stats.put("totalPosts", postMapper.countPosts(null));
            stats.put("totalReplies", replyMapper.countAll());
            stats.put("todayPosts", postMapper.countToday());
            stats.put("totalEvents", campusEventMapper.countAll());
            stats.put("totalLostFound", lostFoundMapper.countAll());
            stats.put("totalProducts", productMapper.countByStatus("on_sale"));
            stats.put("totalNews", campusNewsMapper.countAll());
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }

    @GetMapping("/active-users")
    public Result<List<Map<String, Object>>> getActiveUsers() {
        try {
            List<Map<String, Object>> users = postMapper.findTopPosters(5);
            String[] colors = {"#b84060", "#c8842a", "#3a7abd", "#2a9d6e", "#a09488"};
            for (int i = 0; i < users.size(); i++) {
                users.get(i).put("color", colors[i % colors.length]);
            }
            return Result.success(users);
        } catch (Exception e) {
            return Result.error("获取活跃用户失败：" + e.getMessage());
        }
    }
}
