package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.ReplyTreeDTO;
import com.demo.entity.Reply;
import com.demo.service.NotificationService;
import com.demo.service.PostService;
import com.demo.service.ReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/replies")
public class ReplyController {

    @Autowired
    private ReplyService replyService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PostService postService;

    /**
     * 获取帖子的回复列表（扁平结构，兼容旧接口）
     */
    @GetMapping("/post/{postId}")
    public Result<List<Reply>> getReplies(@PathVariable Integer postId) {
        try {
            List<Reply> replies = replyService.getRepliesByTieId(postId);
            return Result.success(replies);
        } catch (Exception e) {
            return Result.error("获取回复列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取帖子的回复列表（树形结构）
     */
    @GetMapping("/post/{postId}/tree")
    public Result<List<ReplyTreeDTO>> getReplyTree(@PathVariable Integer postId) {
        try {
            List<ReplyTreeDTO> replies = replyService.getReplyTreeByTieId(postId);
            return Result.success(replies);
        } catch (Exception e) {
            return Result.error("获取回复列表失败：" + e.getMessage());
        }
    }

    /**
     * 创建回复
     */
    @PostMapping
    public Result<Reply> createReply(@RequestBody Reply reply) {
        try {
            Reply createdReply = replyService.createReply(reply);

            // 创建通知：给帖子作者发送通知
            try {
                var post = postService.getPostById(reply.getTieId());
                if (post != null && !post.getUserName().equals(reply.getUserName())) {
                    notificationService.createNotification(
                        post.getUserName(),
                        "reply",
                        "有人回复了你的帖子",
                        reply.getUserName() + " 回复了你的帖子：" + post.getPostTitle(),
                        reply.getTieId()
                    );
                }
            } catch (Exception e) {
                // 通知创建失败不影响回复
            }

            // 如果是回复其他回复，给被回复者发送通知
            if (reply.getParentReplyId() != null && reply.getParentReplyId() > 0) {
                try {
                    // 这里可以添加给被回复者发送通知的逻辑
                    // 暂时简化处理
                } catch (Exception e) {
                    // 通知创建失败不影响回复
                }
            }

            return Result.success(createdReply);
        } catch (Exception e) {
            return Result.error("创建回复失败：" + e.getMessage());
        }
    }

    /**
     * 删除回复
     */
    @DeleteMapping("/{replyId}")
    public Result<Void> deleteReply(@PathVariable Integer replyId, @RequestParam String userName) {
        try {
            boolean success = replyService.deleteReply(replyId, userName);
            if (success) {
                return Result.success();
            } else {
                return Result.error("删除失败，无权操作或回复不存在");
            }
        } catch (Exception e) {
            return Result.error("删除回复失败：" + e.getMessage());
        }
    }
}
