package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.UserFile;
import com.demo.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            UserFile userFile = fileService.uploadFile(file, userName);

            Map<String, Object> data = new HashMap<>();
            data.put("fileId", userFile.getFileId());
            data.put("fileName", userFile.getFileName());
            data.put("fileUrl", userFile.getFilePath());
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户上传的文件列表
     */
    @GetMapping("/my")
    public Result<Map<String, Object>> getMyFiles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {
        try {
            String userName = authentication.getName();
            Map<String, Object> data = fileService.getMyFiles(userName, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取文件列表失败：" + e.getMessage());
        }
    }
}
