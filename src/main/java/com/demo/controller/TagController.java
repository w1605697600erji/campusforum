package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Tag;
import com.demo.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 获取热门标签
     */
    @GetMapping("/popular")
    public Result<List<Tag>> getPopularTags(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Tag> tags = tagService.getPopularTags(limit);
            return Result.success(tags);
        } catch (Exception e) {
            return Result.error("获取热门标签失败：" + e.getMessage());
        }
    }

    /**
     * 按标签名获取帖子列表
     */
    @GetMapping("/{tagName}/posts")
    public Result<Map<String, Object>> getPostsByTag(
            @PathVariable String tagName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = tagService.getPostsByTag(tagName, page, pageSize);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取标签帖子失败：" + e.getMessage());
        }
    }
}
