package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CampusNews {
    private Integer newsId;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private String author;
    private String category; // general/academic/activity/notice
    private Integer isPublished;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
