package com.demo.controller;

import com.demo.common.Result;
import com.demo.service.MentionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mentions")
public class MentionController {

    @Autowired
    private MentionService mentionService;

    /**
     * 获取用户的提及列表
     */
    @GetMapping
    public Result<Map<String, Object>> getMentionsForUser(
            @RequestParam String userName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        try {
            Map<String, Object> result = mentionService.getMentionsForUser(userName, page, pageSize);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取提及列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读提及数
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadMentionCount(@RequestParam String userName) {
        try {
            int count = mentionService.getUnreadMentionCount(userName);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("获取未读提及数失败：" + e.getMessage());
        }
    }

    /**
     * 标记提及为已读
     */
    @PutMapping("/{mentionId}/read")
    public Result<Void> markAsRead(@PathVariable Integer mentionId) {
        try {
            mentionService.markAsRead(mentionId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("标记已读失败：" + e.getMessage());
        }
    }
}
