package com.demo.service;

import com.demo.entity.CampusNews;
import com.demo.mapper.CampusNewsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CampusNewsService {

    @Autowired
    private CampusNewsMapper campusNewsMapper;

    public CampusNews createNews(CampusNews news) {
        if (news.getIsPublished() == null) news.setIsPublished(0);
        if (news.getViewCount() == null) news.setViewCount(0);
        campusNewsMapper.insert(news);
        return news;
    }

    public CampusNews getNewsById(Integer newsId) {
        campusNewsMapper.incrementViewCount(newsId);
        return campusNewsMapper.findById(newsId);
    }

    public Map<String, Object> getPublishedNews(String category, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<CampusNews> newsList;
        int total;
        if (category != null && !category.isEmpty()) {
            newsList = campusNewsMapper.findByCategory(category, offset, pageSize);
            total = campusNewsMapper.countByCategory(category);
        } else {
            newsList = campusNewsMapper.findPublished(offset, pageSize);
            total = campusNewsMapper.countPublished();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("news", newsList);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public Map<String, Object> getAllNews(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<CampusNews> newsList = campusNewsMapper.findAll(offset, pageSize);
        int total = campusNewsMapper.countAll();

        Map<String, Object> result = new HashMap<>();
        result.put("news", newsList);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean updateNews(CampusNews news) {
        return campusNewsMapper.update(news) > 0;
    }

    public boolean deleteNews(Integer newsId) {
        return campusNewsMapper.deleteById(newsId) > 0;
    }
}
