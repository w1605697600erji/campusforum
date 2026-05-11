package com.demo.service;

import com.demo.mapper.ReplyLikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ReplyLikeService {

    @Autowired
    private ReplyLikeMapper replyLikeMapper;

    public boolean toggleLike(Integer replyId, String userName) {
        if (replyLikeMapper.countByReplyAndUser(replyId, userName) > 0) {
            replyLikeMapper.deleteByReplyAndUser(replyId, userName);
            return false; // 取消点赞
        } else {
            replyLikeMapper.insert(replyId, userName);
            return true; // 点赞
        }
    }

    public boolean isLiked(Integer replyId, String userName) {
        return replyLikeMapper.countByReplyAndUser(replyId, userName) > 0;
    }

    public int getLikeCount(Integer replyId) {
        return replyLikeMapper.countByReply(replyId);
    }

    public Map<String, Object> getLikeInfo(Integer replyId, String userName) {
        Map<String, Object> info = new HashMap<>();
        info.put("liked", isLiked(replyId, userName));
        info.put("likeCount", getLikeCount(replyId));
        return info;
    }
}
