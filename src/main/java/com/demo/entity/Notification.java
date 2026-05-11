package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notification {
    private Long notificationId;
    private String userName;
    private String type; // reply, like, system
    private String title;
    private String content;
    private Integer relatedId;
    private Boolean isRead;
    private LocalDateTime createTime;
}
