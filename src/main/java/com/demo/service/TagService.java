package com.demo.service;

import com.demo.entity.Post;
import com.demo.entity.Tag;
import com.demo.mapper.PostMapper;
import com.demo.mapper.PostTagMapper;
import com.demo.mapper.TagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private PostTagMapper postTagMapper;

    @Autowired
    private PostMapper postMapper;

    /**
     * 获取热门标签
     */
    public List<Tag> getPopularTags(int limit) {
        return tagMapper.findPopular(limit);
    }

    /**
     * 设置帖子的标签（替换原有标签）
     */
    @Transactional
    public void setTagsForTie(Integer tieId, List<String> tagNames) {
        // 获取原有标签，用于减少帖子计数
        List<Tag> oldTags = tagMapper.findByTieId(tieId);
        for (Tag oldTag : oldTags) {
            tagMapper.decrementPostCount(oldTag.getTagId());
        }

        // 删除原有标签关联
        postTagMapper.deleteByTieId(tieId);

        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }

        // 为每个标签名称：查找或创建标签，然后插入关联
        for (String tagName : tagNames) {
            tagName = tagName.trim();
            if (tagName.isEmpty()) {
                continue;
            }

            Tag tag = tagMapper.findByName(tagName);
            if (tag == null) {
                tag = new Tag();
                tag.setTagName(tagName);
                tagMapper.insert(tag);
            }

            postTagMapper.insert(tieId, tag.getTagId());
            tagMapper.incrementPostCount(tag.getTagId());
        }
    }

    /**
     * 获取帖子的所有标签
     */
    public List<Tag> getTagsByTieId(Integer tieId) {
        return tagMapper.findByTieId(tieId);
    }

    /**
     * 按标签名获取帖子列表（分页）
     */
    public Map<String, Object> getPostsByTag(String tagName, int page, int pageSize) {
        Tag tag = tagMapper.findByName(tagName);
        if (tag == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("posts", new ArrayList<>());
            result.put("total", 0);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", 0);
            return result;
        }

        int offset = (page - 1) * pageSize;
        List<Integer> tieIds = postTagMapper.findTieIdsByTagId(tag.getTagId(), offset, pageSize);
        int total = postTagMapper.countByTagId(tag.getTagId());

        // 根据tieId获取帖子详情
        List<Post> posts = new ArrayList<>();
        for (Integer tieId : tieIds) {
            Post post = postMapper.getPostById(tieId);
            if (post != null) {
                posts.add(post);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("posts", posts);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        return result;
    }
}
