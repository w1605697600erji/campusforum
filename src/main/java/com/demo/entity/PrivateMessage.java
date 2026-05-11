package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PrivateMessage {
    private Integer messageId;
    private String senderName;
    private String receiverName;
    private String messageContent;
    private String messageType; // text, image, product
    private Integer productId;
    private Integer isRead;
    private LocalDateTime sendTime;
}
