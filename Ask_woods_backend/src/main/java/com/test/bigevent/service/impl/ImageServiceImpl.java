package com.test.bigevent.service.impl;

import com.test.bigevent.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
public class ImageServiceImpl implements ImageService {

    @Value("${app.image.upload.path:./uploads/images}")
    private String uploadPath;

    @Value("${app.image.max-size:5242880}") // 5MB
    private long maxFileSize;

    @Value("${app.image.allowed-types:image/jpeg,image/png,image/gif,image/webp}")
    private String allowedTypes;

    @Value("${app.image.base-url:/api/images}")
    private String baseUrl;

    @Override
    public String uploadImage(MultipartFile file, Integer activityId) throws IOException {
        try {
            log.info("开始上传图片，文件名: {}, 活动ID: {}", file.getOriginalFilename(), activityId);

            // 验证图片
            ImageValidationResult validation = validateImage(file);
            if (!validation.isValid()) {
                throw new IllegalArgumentException(validation.getMessage());
            }

            // 创建上传目录
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String filename = generateUniqueFilename(extension);

            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            // 生成访问URL
            String imageUrl = baseUrl + "/" + filename;

            log.info("图片上传成功，文件名: {}, URL: {}", filename, imageUrl);
            return imageUrl;

        } catch (Exception e) {
            log.error("图片上传失败，文件名: {}, 错误: {}", file.getOriginalFilename(), e.getMessage(), e);
            throw new IOException("图片上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String processBase64Image(String base64Data, Integer activityId) throws IOException {
        try {
            log.info("开始处理Base64图片，活动ID: {}", activityId);

            // 验证Base64数据
            ImageValidationResult validation = validateBase64Image(base64Data);
            if (!validation.isValid()) {
                throw new IllegalArgumentException(validation.getMessage());
            }

            // 解析Base64数据
            String[] parts = base64Data.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException("无效的Base64图片格式");
            }

            String header = parts[0];
            String data = parts[1];

            // 获取文件类型
            String mimeType = extractMimeType(header);
            String extension = getExtensionFromMimeType(mimeType);

            // 解码Base64数据
            byte[] imageBytes = Base64.getDecoder().decode(data);

            // 验证文件大小
            if (imageBytes.length > maxFileSize) {
                throw new IllegalArgumentException("图片文件过大，最大支持 " + (maxFileSize / 1024 / 1024) + "MB");
            }

            // 创建上传目录
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String filename = generateUniqueFilename(extension);

            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            Files.write(filePath, imageBytes);

            // 生成访问URL
            String imageUrl = baseUrl + "/" + filename;

            log.info("Base64图片处理成功，文件名: {}, URL: {}", filename, imageUrl);
            return imageUrl;

        } catch (Exception e) {
            log.error("Base64图片处理失败，活动ID: {}, 错误: {}", activityId, e.getMessage(), e);
            throw new IOException("Base64图片处理失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteImage(String imageUrl) {
        try {
            if (!StringUtils.hasText(imageUrl)) {
                return false;
            }

            // 从URL中提取文件名
            String filename = extractFilenameFromUrl(imageUrl);
            if (filename == null) {
                return false;
            }

            // 构建文件路径
            Path filePath = Paths.get(uploadPath, filename);

            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                log.warn("要删除的图片文件不存在: {}", filePath);
                return false;
            }

            // 删除文件
            Files.delete(filePath);
            log.info("图片删除成功: {}", filename);
            return true;

        } catch (Exception e) {
            log.error("图片删除失败，URL: {}, 错误: {}", imageUrl, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public ImageValidationResult validateImage(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ImageValidationResult.failure("图片文件不能为空");
            }

            // 检查文件大小
            if (file.getSize() > maxFileSize) {
                return ImageValidationResult.failure("图片文件过大，最大支持 " + (maxFileSize / 1024 / 1024) + "MB");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            if (!isAllowedImageType(contentType)) {
                return ImageValidationResult.failure("不支持的图片格式，支持的类型: " + allowedTypes);
            }

            // 检查文件名
            String originalFilename = file.getOriginalFilename();
            if (!StringUtils.hasText(originalFilename)) {
                return ImageValidationResult.failure("图片文件名不能为空");
            }

            return ImageValidationResult.success(contentType, file.getSize());

        } catch (Exception e) {
            log.error("图片验证失败，错误: {}", e.getMessage(), e);
            return ImageValidationResult.failure("图片验证失败: " + e.getMessage());
        }
    }

    @Override
    public ImageValidationResult validateBase64Image(String base64Data) {
        try {
            if (!StringUtils.hasText(base64Data)) {
                return ImageValidationResult.failure("Base64图片数据不能为空");
            }

            // 检查数据格式
            if (!base64Data.contains(",")) {
                return ImageValidationResult.failure("无效的Base64图片格式");
            }

            String[] parts = base64Data.split(",");
            if (parts.length != 2) {
                return ImageValidationResult.failure("无效的Base64图片格式");
            }

            // 检查MIME类型
            String header = parts[0];
            String mimeType = extractMimeType(header);
            if (!isAllowedImageType(mimeType)) {
                return ImageValidationResult.failure("不支持的图片格式，支持的类型: " + allowedTypes);
            }

            // 检查数据大小
            String data = parts[1];
            byte[] imageBytes = Base64.getDecoder().decode(data);
            if (imageBytes.length > maxFileSize) {
                return ImageValidationResult.failure("图片文件过大，最大支持 " + (maxFileSize / 1024 / 1024) + "MB");
            }

            return ImageValidationResult.success(mimeType, imageBytes.length);

        } catch (Exception e) {
            log.error("Base64图片验证失败，错误: {}", e.getMessage(), e);
            return ImageValidationResult.failure("Base64图片验证失败: " + e.getMessage());
        }
    }

    /**
     * 生成唯一文件名
     */
    private String generateUniqueFilename(String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return "activity_" + System.currentTimeMillis() + "_" + uuid + "." + extension;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg"; // 默认扩展名
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 从MIME类型获取扩展名
     */
    private String getExtensionFromMimeType(String mimeType) {
        if (mimeType == null) return "jpg";

        switch (mimeType.toLowerCase()) {
            case "image/jpeg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/webp":
                return "webp";
            default:
                return "jpg";
        }
    }

    /**
     * 从Base64头部提取MIME类型
     */
    private String extractMimeType(String header) {
        if (header == null || !header.startsWith("data:")) {
            return "image/jpeg"; // 默认类型
        }

        String mimeType = header.substring(5); // 移除 "data:"
        if (mimeType.contains(";")) {
            mimeType = mimeType.substring(0, mimeType.indexOf(";"));
        }

        return mimeType;
    }

    /**
     * 检查是否为允许的图片类型
     */
    private boolean isAllowedImageType(String mimeType) {
        if (mimeType == null) return false;

        String[] allowed = allowedTypes.split(",");
        for (String type : allowed) {
            if (type.trim().equalsIgnoreCase(mimeType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从URL中提取文件名
     */
    private String extractFilenameFromUrl(String imageUrl) {
        if (imageUrl == null || !imageUrl.contains("/")) {
            return null;
        }

        String filename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
        return filename.isEmpty() ? null : filename;
    }
}
