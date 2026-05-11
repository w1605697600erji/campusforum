package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Tag {
    private Integer tagId;
    private String tagName;
    private Integer postCount;
    private LocalDateTime createTime;
}
