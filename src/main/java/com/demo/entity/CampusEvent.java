package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CampusEvent {
    private Integer eventId;
    private String title;
    private String content;
    private String location;
    private LocalDateTime eventTime;
    private String organizer;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String coverImage;
    private String userName;
    private LocalDateTime createTime;
    private String status; // upcoming/ongoing/ended/cancelled
}
