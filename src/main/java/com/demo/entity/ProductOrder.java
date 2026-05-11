package com.demo.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductOrder {
    private Integer orderId;
    private String orderNo;
    private Integer productId;
    private String sellerName;
    private String buyerName;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private String status; // pending_payment/paid/completed/cancelled
    private LocalDateTime paymentTime;
    private LocalDateTime completeTime;
    private String cancelReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
