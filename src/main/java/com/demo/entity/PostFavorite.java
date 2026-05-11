package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostFavorite {
    private Integer favoriteId;
    private Integer tieId;
    private String userName;
    private LocalDateTime createTime;
}
