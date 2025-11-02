package com.test.bigevent.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 图片服务接口
 * 用于处理活动封面图片的上传、存储和管理
 */
public interface ImageService {

    /**
     * 上传图片文件
     * @param file 图片文件
     * @param activityId 活动ID（可选，用于关联）
     * @return 图片访问URL
     * @throws IOException 文件处理异常
     */
    String uploadImage(MultipartFile file, Integer activityId) throws IOException;

    /**
     * 处理Base64编码的图片数据
     * @param base64Data Base64编码的图片数据
     * @param activityId 活动ID（可选，用于关联）
     * @return 图片访问URL
     * @throws IOException 文件处理异常
     */
    String processBase64Image(String base64Data, Integer activityId) throws IOException;

    /**
     * 删除图片
     * @param imageUrl 图片URL
     * @return 是否删除成功
     */
    boolean deleteImage(String imageUrl);

    /**
     * 验证图片文件
     * @param file 图片文件
     * @return 验证结果
     */
    ImageValidationResult validateImage(MultipartFile file);

    /**
     * 验证Base64图片数据
     * @param base64Data Base64编码的图片数据
     * @return 验证结果
     */
    ImageValidationResult validateBase64Image(String base64Data);

    /**
     * 图片验证结果
     */
    class ImageValidationResult {
        private boolean valid;
        private String message;
        private String fileType;
        private long fileSize;

        public ImageValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public ImageValidationResult(boolean valid, String message, String fileType, long fileSize) {
            this.valid = valid;
            this.message = message;
            this.fileType = fileType;
            this.fileSize = fileSize;
        }

        // Getters and Setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getFileType() { return fileType; }
        public void setFileType(String fileType) { this.fileType = fileType; }

        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }

        // 静态工厂方法
        public static ImageValidationResult success(String fileType, long fileSize) {
            return new ImageValidationResult(true, "图片验证通过", fileType, fileSize);
        }

        public static ImageValidationResult failure(String message) {
            return new ImageValidationResult(false, message);
        }
    }
}
