package com.demo.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TreeHolePost {
    private Integer id;

    @NotBlank(message = "内容不能为空")
    @Size(min = 1, max = 5000, message = "内容长度在 1 到 5000 个字符")
    private String content;

    private String userName;
    private LocalDateTime createTime;
    private Integer likeCount;
    private Integer viewCount;
}
