package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostLike {
    private Integer likeId;
    private Integer tieId;
    private String userName;
    private LocalDateTime createTime;
}
