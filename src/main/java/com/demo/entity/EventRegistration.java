package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EventRegistration {
    private Integer registrationId;
    private Integer eventId;
    private String userName;
    private LocalDateTime createTime;
}
