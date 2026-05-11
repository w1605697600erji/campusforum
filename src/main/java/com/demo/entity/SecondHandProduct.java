package com.demo.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SecondHandProduct {
    private Integer productId;
    private String userName;
    private String productName;
    private String productDescription;
    private String productCondition;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String productImages;
    private String category;
    private String status; // on_sale/sold/reserved
    private Integer viewCount;
    private Integer wantCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
