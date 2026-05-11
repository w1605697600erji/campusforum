package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.LostFound;
import com.demo.service.LostFoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/lost-found")
public class LostFoundController {

    @Autowired
    private LostFoundService lostFoundService;

    @GetMapping
    public Result<Map<String, Object>> getItemList(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = lostFoundService.getItemList(type, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<LostFound> getItemById(@PathVariable Integer id) {
        try {
            LostFound item = lostFoundService.getItemById(id);
            if (item == null) return Result.error("信息不存在");
            return Result.success(item);
        } catch (Exception e) {
            return Result.error("获取详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    public Result<LostFound> createItem(@RequestBody LostFound item, Authentication authentication) {
        try {
            item.setUserName(authentication.getName());
            LostFound created = lostFoundService.createItem(item);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("发布失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestParam String status) {
        try {
            if (lostFoundService.updateStatus(id, status)) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(@PathVariable Integer id) {
        try {
            if (lostFoundService.deleteItem(id)) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
