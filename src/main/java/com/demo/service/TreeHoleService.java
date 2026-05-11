package com.demo.service;

import com.demo.entity.TreeHolePost;
import com.demo.entity.TreeHoleReply;
import com.demo.mapper.TreeHoleMapper;
import com.demo.mapper.TreeHoleReplyMapper;
import com.demo.util.SensitiveWordFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TreeHoleService {

    @Autowired
    private TreeHoleMapper treeHoleMapper;

    @Autowired
    private TreeHoleReplyMapper treeHoleReplyMapper;

    @Autowired
    private PointsService pointsService;

    public Map<String, Object> getList(Integer page, Integer pageSize) {
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        int offset = (page - 1) * pageSize;
        List<TreeHolePost> posts = treeHoleMapper.list(offset, pageSize);
        int total = treeHoleMapper.count();

        Map<String, Object> result = new HashMap<>();
        result.put("posts", posts);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public TreeHolePost getById(Integer id) {
        treeHoleMapper.updateViewCount(id);
        return treeHoleMapper.getById(id);
    }

    @Transactional
    public TreeHolePost create(TreeHolePost post) {
        if (SensitiveWordFilter.containsSensitiveWord(post.getContent())) {
            String matchedWord = SensitiveWordFilter.getMatchedWord(post.getContent());
            throw new RuntimeException("内容包含敏感词：" + matchedWord);
        }

        treeHoleMapper.create(post);

        try {
            pointsService.awardPoints(post.getUserName(), 5);
        } catch (Exception e) {
            // 积分操作失败不影响发帖
        }

        return post;
    }

    @Transactional
    public boolean delete(Integer id, String userName, String userRole) {
        TreeHolePost post = treeHoleMapper.getById(id);
        if (post == null) return false;

        if (!post.getUserName().equals(userName) &&
            !"admin".equals(userRole) &&
            !"boss".equals(userRole)) {
            return false;
        }

        treeHoleReplyMapper.deleteByTreeHoleId(id);
        return treeHoleMapper.delete(id) > 0;
    }

    public List<TreeHoleReply> getReplies(Integer treeHoleId) {
        return treeHoleReplyMapper.listByTreeHoleId(treeHoleId);
    }

    @Transactional
    public TreeHoleReply createReply(TreeHoleReply reply) {
        if (SensitiveWordFilter.containsSensitiveWord(reply.getContent())) {
            String matchedWord = SensitiveWordFilter.getMatchedWord(reply.getContent());
            throw new RuntimeException("回复内容包含敏感词：" + matchedWord);
        }

        treeHoleReplyMapper.create(reply);

        try {
            pointsService.awardPoints(reply.getUserName(), 2);
        } catch (Exception e) {
            // 积分操作失败不影响回复
        }

        return reply;
    }

    public boolean deleteReply(Integer replyId, String userName, String userRole) {
        TreeHoleReply reply = treeHoleReplyMapper.getById(replyId);
        if (reply == null) return false;

        if (!reply.getUserName().equals(userName) &&
            !"admin".equals(userRole) &&
            !"boss".equals(userRole)) {
            return false;
        }

        return treeHoleReplyMapper.delete(replyId) > 0;
    }

    /**
     * 获取所有帖子（用于管理后台）
     */
    public List<TreeHolePost> getAllPosts() {
        return treeHoleMapper.list(0, Integer.MAX_VALUE);
    }
}
