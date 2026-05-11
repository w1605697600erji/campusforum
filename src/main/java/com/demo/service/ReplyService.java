package com.demo.service;

import com.demo.dto.ReplyTreeDTO;
import com.demo.entity.Reply;
import com.demo.mapper.ReplyMapper;
import com.demo.util.SensitiveWordFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReplyService {

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private MentionService mentionService;

    @Autowired
    private PointsService pointsService;

    /**
     * 获取帖子的回复列表（扁平结构）
     */
    public List<Reply> getRepliesByTieId(Integer tieId) {
        return replyMapper.listRepliesByTieId(tieId);
    }

    /**
     * 获取帖子的回复列表（树形结构）
     */
    public List<ReplyTreeDTO> getReplyTreeByTieId(Integer tieId) {
        List<Reply> allReplies = replyMapper.listRepliesByTieId(tieId);

        // 转换为 DTO
        List<ReplyTreeDTO> dtos = new ArrayList<>();
        for (Reply reply : allReplies) {
            dtos.add(ReplyTreeDTO.fromReply(reply));
        }

        // 构建树形结构
        return buildReplyTree(dtos);
    }

    /**
     * 构建回复树
     */
    private List<ReplyTreeDTO> buildReplyTree(List<ReplyTreeDTO> allReplies) {
        Map<Integer, ReplyTreeDTO> replyMap = new HashMap<>();
        List<ReplyTreeDTO> rootReplies = new ArrayList<>();

        // 第一遍：建立 replyId -> DTO 的映射
        for (ReplyTreeDTO reply : allReplies) {
            replyMap.put(reply.getReplyId(), reply);
        }

        // 第二遍：构建树形结构
        for (ReplyTreeDTO reply : allReplies) {
            if (reply.getParentReplyId() == null || reply.getParentReplyId() == 0) {
                // 顶级回复
                rootReplies.add(reply);
            } else {
                // 子回复，添加到父回复的 children 中
                ReplyTreeDTO parent = replyMap.get(reply.getParentReplyId());
                if (parent != null) {
                    parent.addChild(reply);
                } else {
                    // 父回复不存在，作为顶级回复处理
                    rootReplies.add(reply);
                }
            }
        }

        return rootReplies;
    }

    /**
     * 创建回复
     */
    public Reply createReply(Reply reply) {
        // 敏感词过滤
        if (SensitiveWordFilter.containsSensitiveWord(reply.getReplyContent())) {
            String matchedWord = SensitiveWordFilter.getMatchedWord(reply.getReplyContent());
            throw new RuntimeException("回复内容包含敏感词：" + matchedWord);
        }

        replyMapper.createReply(reply);

        // 处理 @提及
        try {
            mentionService.parseAndCreateMentions(reply.getReplyContent(), reply.getTieId(), reply.getReplyId());
        } catch (Exception e) {
            // 提及处理失败不影响回复
        }

        // 回复加积分
        try {
            pointsService.awardPoints(reply.getUserName(), 2);
        } catch (Exception e) {
            // 积分操作失败不影响回复
        }

        return reply;
    }

    /**
     * 删除回复
     */
    public boolean deleteReply(Integer replyId, String userName) {
        return replyMapper.deleteReply(replyId, userName) > 0;
    }
}
