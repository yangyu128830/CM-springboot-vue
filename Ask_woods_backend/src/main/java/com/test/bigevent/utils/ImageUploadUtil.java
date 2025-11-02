package com.test.bigevent.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * 图片上传工具类
 */
public class ImageUploadUtil {

    // 允许的图片类型
    private static final List<String> ALLOWED_IMAGE_TYPES = List.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    // 最大文件大小 (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /**
     * 验证图片文件
     */
    public static void validateImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("图片文件不能为空");
        }

        // 验证文件类型
        if (!ALLOWED_IMAGE_TYPES.contains(image.getContentType())) {
            throw new IllegalArgumentException("不支持的文件类型：" + image.getContentType() +
                    "，支持的格式：JPEG, JPG, PNG, GIF, WEBP");
        }

        // 验证文件大小
        if (image.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小超过限制：" +
                    String.format("%.2f", image.getSize() / 1024.0 / 1024.0) + "MB，最大允许5MB");
        }
    }

    /**
     * 保存图片文件
     */
    public static String saveImage(MultipartFile image, String uploadDir) throws IOException {
        // 验证文件
        validateImage(image);

        // 创建上传目录
        createUploadDirectory(uploadDir);

        // 生成唯一文件名
        String originalFilename = image.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + fileExtension;

        // 保存文件
        Path filePath = Paths.get(uploadDir, filename);
        Files.copy(image.getInputStream(), filePath);

        // 返回文件访问路径
        return "/uploads/" + uploadDir.substring(uploadDir.indexOf("uploads/") + 8) + "/" + filename;
    }

    /**
     * 创建上传目录
     */
    public static void createUploadDirectory(String uploadDir) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    /**
     * 删除图片文件
     */
    public static boolean deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return false;
        }

        try {
            // 将URL转换为文件路径
            String filePath = imageUrl.replace("/uploads/", "uploads/");
            Path path = Paths.get(filePath);

            if (Files.exists(path)) {
                Files.delete(path);
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }

        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }

        return "";
    }

    /**
     * 检查是否为图片文件
     */
    public static boolean isImageFile(String contentType) {
        return ALLOWED_IMAGE_TYPES.contains(contentType);
    }
}
