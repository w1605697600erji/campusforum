package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private String userName;
    private String userPassword;
    private LocalDateTime userRegisterTime;
    private String userEmail;
    private String userGender;
    private String userBio;
    private String role;
    private String status;
    private Integer continuousCheckinDays;
    private LocalDateTime lastCheckinDate;
    private String userPromptJson;
    private LocalDateTime lastPromptUpdateTime;
    private Integer points;
    private String level;
}
