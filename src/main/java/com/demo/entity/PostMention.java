package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostMention {
    private Integer mentionId;
    private Integer tieId;
    private Integer replyId;
    private String mentionedUser;
    private Integer isRead;
    private LocalDateTime createTime;
}
