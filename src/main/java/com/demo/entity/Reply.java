package com.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Reply {
    private Integer replyId;
    private String replyContent;
    private LocalDateTime replyCreateTime;
    private String userName;
    private Integer tieId;
    private Integer parentReplyId; // 父回复ID（用于嵌套回复）
    private Integer likeCount; // 点赞数

    @JsonIgnore
    private List<Reply> children = new ArrayList<>(); // 子回复列表

    /**
     * 添加子回复
     */
    public void addChild(Reply child) {
        this.children.add(child);
    }
}
