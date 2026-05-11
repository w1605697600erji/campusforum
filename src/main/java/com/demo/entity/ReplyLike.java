package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReplyLike {
    private Integer likeId;
    private Integer replyId;
    private String userName;
    private LocalDateTime createTime;
}
