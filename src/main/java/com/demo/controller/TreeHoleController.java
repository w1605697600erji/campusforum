package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.TreeHolePost;
import com.demo.entity.TreeHoleReply;
import com.demo.service.TreeHoleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/treehole")
public class TreeHoleController {

    @Autowired
    private TreeHoleService treeHoleService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = treeHoleService.getList(page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取树洞列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<TreeHolePost> getById(@PathVariable Integer id) {
        try {
            TreeHolePost post = treeHoleService.getById(id);
            if (post == null) return Result.error("树洞不存在");
            return Result.success(post);
        } catch (Exception e) {
            return Result.error("获取树洞详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    public Result<TreeHolePost> create(@Valid @RequestBody TreeHolePost post) {
        try {
            TreeHolePost created = treeHoleService.create(post);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("发布失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @PathVariable Integer id,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_BOSS"));
            String role = isAdmin ? "admin" : "user";
            boolean success = treeHoleService.delete(id, userName, role);
            if (success) return Result.success();
            return Result.error("删除失败，无权操作或帖子不存在");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}/replies")
    public Result<List<TreeHoleReply>> getReplies(@PathVariable Integer id) {
        try {
            List<TreeHoleReply> replies = treeHoleService.getReplies(id);
            return Result.success(replies);
        } catch (Exception e) {
            return Result.error("获取回复失败：" + e.getMessage());
        }
    }

    @PostMapping("/{id}/replies")
    public Result<TreeHoleReply> createReply(
            @PathVariable Integer id,
            @Valid @RequestBody TreeHoleReply reply) {
        try {
            reply.setTreeHoleId(id);
            TreeHoleReply created = treeHoleService.createReply(reply);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("回复失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/replies/{replyId}")
    public Result<Void> deleteReply(
            @PathVariable Integer replyId,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_BOSS"));
            String role = isAdmin ? "admin" : "user";
            boolean success = treeHoleService.deleteReply(replyId, userName, role);
            if (success) return Result.success();
            return Result.error("删除失败，无权操作或回复不存在");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
