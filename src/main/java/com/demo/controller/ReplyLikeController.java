package com.demo.controller;

import com.demo.common.Result;
import com.demo.service.ReplyLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reply-likes")
public class ReplyLikeController {

    @Autowired
    private ReplyLikeService replyLikeService;

    @PostMapping("/{replyId}/toggle")
    public Result<Map<String, Object>> toggleLike(@PathVariable Integer replyId, Authentication authentication) {
        try {
            boolean liked = replyLikeService.toggleLike(replyId, authentication.getName());
            int likeCount = replyLikeService.getLikeCount(replyId);
            return Result.success(Map.of("liked", liked, "likeCount", likeCount));
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    @GetMapping("/{replyId}/check")
    public Result<Map<String, Object>> checkLike(@PathVariable Integer replyId, Authentication authentication) {
        try {
            String userName = authentication != null ? authentication.getName() : null;
            if (userName == null) {
                return Result.success(Map.of("liked", false, "likeCount", replyLikeService.getLikeCount(replyId)));
            }
            return Result.success(replyLikeService.getLikeInfo(replyId, userName));
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
