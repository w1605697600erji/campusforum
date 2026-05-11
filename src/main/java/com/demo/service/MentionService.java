package com.demo.service;

import com.demo.entity.PostMention;
import com.demo.mapper.PostMentionMapper;
import com.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MentionService {

    @Autowired
    private PostMentionMapper postMentionMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    private static final Pattern MENTION_PATTERN = Pattern.compile("@(\\w+)");

    /**
     * 解析内容中的@用户名，创建提及记录和通知
     */
    @Transactional
    public void parseAndCreateMentions(String content, Integer tieId, Integer replyId) {
        if (content == null || content.isEmpty()) {
            return;
        }

        Matcher matcher = MENTION_PATTERN.matcher(content);
        while (matcher.find()) {
            String userName = matcher.group(1);

            // 检查用户是否存在
            if (userMapper.countByUserName(userName) > 0) {
                // 插入提及记录
                PostMention mention = new PostMention();
                mention.setTieId(tieId);
                mention.setReplyId(replyId);
                mention.setMentionedUser(userName);
                postMentionMapper.insert(mention);

                // 创建通知
                try {
                    notificationService.createNotification(
                            userName,
                            "mention",
                            "你被@了",
                            "有人在帖子中@了你",
                            tieId
                    );
                } catch (Exception e) {
                    // 通知创建失败不影响提及记录
                }
            }
        }
    }

    /**
     * 获取用户的提及列表（分页）
     */
    public Map<String, Object> getMentionsForUser(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<PostMention> mentions = postMentionMapper.findByMentionedUser(userName, offset, pageSize);
        int total = postMentionMapper.countByMentionedUser(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("mentions", mentions);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        return result;
    }

    /**
     * 获取未读提及数
     */
    public int getUnreadMentionCount(String userName) {
        return postMentionMapper.countUnreadByMentionedUser(userName);
    }

    /**
     * 标记提及为已读
     */
    public void markAsRead(Integer mentionId) {
        postMentionMapper.markAsRead(mentionId);
    }
}
