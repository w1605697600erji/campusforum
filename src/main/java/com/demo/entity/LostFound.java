package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LostFound {
    private Integer id;
    private String title;
    private String description;
    private String location;
    private String type; // lost/found
    private String image;
    private String contactInfo;
    private String status; // open/closed
    private String userName;
    private LocalDateTime createTime;
}
