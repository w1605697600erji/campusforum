package com.demo.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserFile {
    private Long fileId;
    private String userName;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private LocalDateTime uploadTime;
}
