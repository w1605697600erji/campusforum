package com.demo.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Post {
    private Integer postId;
    
    @NotBlank(message = "帖子标题不能为空")
    @Size(min = 5, max = 200, message = "标题长度在 5 到 200 个字符")
    private String postTitle;
    
    @NotBlank(message = "帖子内容不能为空")
    @Size(min = 10, max = 5000, message = "内容长度在 10 到 5000 个字符")
    private String postContent;
    
    private String postSummary;
    private LocalDateTime createTime;
    private String userName;
    
    @NotBlank(message = "分类不能为空")
    private String category; // 分类：学习、生活、技术、二手
    
    private Integer replyCount; // 回复数
    private Integer likeCount; // 点赞数
    private Integer viewCount; // 浏览数
    private Integer isAnonymous; // 是否匿名 0否 1是
    private Integer isPinned; // 是否置顶 0否 1是
    private Integer isFeatured; // 是否精选 0否 1是
    private String tieImage; // 帖子图片路径（逗号分隔多图）

    private java.util.List<String> tags; // 标签名称列表（非数据库字段，用于创建/更新时传入）
}
