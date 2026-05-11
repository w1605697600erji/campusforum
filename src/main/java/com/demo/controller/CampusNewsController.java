package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.CampusNews;
import com.demo.service.CampusNewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/news")
public class CampusNewsController {

    @Autowired
    private CampusNewsService campusNewsService;

    @GetMapping
    public Result<Map<String, Object>> getPublishedNews(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = campusNewsService.getPublishedNews(category, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取资讯列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{newsId}")
    public Result<CampusNews> getNewsById(@PathVariable Integer newsId) {
        try {
            CampusNews news = campusNewsService.getNewsById(newsId);
            if (news == null) return Result.error("资讯不存在");
            return Result.success(news);
        } catch (Exception e) {
            return Result.error("获取资讯详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    public Result<CampusNews> createNews(@RequestBody CampusNews news) {
        try {
            CampusNews created = campusNewsService.createNews(news);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("创建资讯失败：" + e.getMessage());
        }
    }

    @PutMapping("/{newsId}")
    public Result<Void> updateNews(@PathVariable Integer newsId, @RequestBody CampusNews news) {
        try {
            news.setNewsId(newsId);
            if (campusNewsService.updateNews(news)) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新资讯失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{newsId}")
    public Result<Void> deleteNews(@PathVariable Integer newsId) {
        try {
            if (campusNewsService.deleteNews(newsId)) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除资讯失败：" + e.getMessage());
        }
    }

    @GetMapping("/admin/all")
    public Result<Map<String, Object>> getAllNews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = campusNewsService.getAllNews(page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取资讯列表失败：" + e.getMessage());
        }
    }
}
