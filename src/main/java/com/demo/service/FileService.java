package com.demo.service;

import com.demo.entity.UserFile;
import com.demo.mapper.FileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
public class FileService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );
    private static final String UPLOAD_DIR = "./uploads/";

    @Autowired
    private FileMapper fileMapper;

    /**
     * 上传文件
     */
    public UserFile uploadFile(MultipartFile file, String userName) throws IOException {
        // 校验文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }

        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过5MB");
        }

        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("仅支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // 校验扩展名
        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("仅支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // 创建上传目录
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // UUID 重命名避免冲突
        String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String filePath = UPLOAD_DIR + newFileName;

        // 保存文件到磁盘
        file.transferTo(new File(filePath));

        // 保存元数据到数据库
        UserFile userFile = new UserFile();
        userFile.setUserName(userName);
        userFile.setFileName(originalName);
        userFile.setFilePath("/uploads/" + newFileName);
        userFile.setFileSize(file.getSize());
        userFile.setFileType(contentType);
        fileMapper.insert(userFile);

        return userFile;
    }

    /**
     * 根据ID查询文件
     */
    public UserFile findById(Long fileId) {
        return fileMapper.findById(fileId);
    }

    /**
     * 查询用户文件列表（分页）
     */
    public Map<String, Object> getMyFiles(String userName, Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }

        int offset = (page - 1) * pageSize;
        List<UserFile> files = fileMapper.findByUserName(userName, offset, pageSize);
        int total = fileMapper.countByUserName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("files", files);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        return result;
    }
}
