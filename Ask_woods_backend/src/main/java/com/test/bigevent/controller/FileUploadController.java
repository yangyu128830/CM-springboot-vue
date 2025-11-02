package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Autowired
    private UserService userService;

    // 头像上传目录
    private static final String AVATAR_UPLOAD_DIR = "uploads/avatars/";

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        try {
            System.out.println("=== 头像上传开始 ===");

            // 获取当前用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return Result.error("未登录或token无效");
            }

            Object principal = authentication.getPrincipal();

            if (!(principal instanceof Map)) {
                return Result.error("用户认证信息无效");
            }

            Map<String, Object> claims = (Map<String, Object>) principal;
            Object userIdObj = claims.get("userId");

            if (userIdObj == null) {
                return Result.error("用户ID获取失败");
            }

            String userId = userIdObj.toString();
            System.out.println("头像上传 - 用户ID: " + userId);
            System.out.println("用户ID: " + userId);

            // 验证文件
            if (file.isEmpty()) {
                return Result.error("请选择要上传的头像文件");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只支持上传图片文件");
            }

            // 检查文件大小 (最大2MB)
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }

            // 创建上传目录
            Path uploadPath = Paths.get(AVATAR_UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("创建头像上传目录: " + uploadPath.toAbsolutePath());
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + fileExtension;

            // 保存文件
            Path filePath = uploadPath.resolve(newFilename);
            Files.write(filePath, file.getBytes());

            // 生成访问URL (相对路径)
            String avatarUrl = "/uploads/avatars/" + newFilename;
            System.out.println("头像保存路径: " + filePath.toAbsolutePath());
            System.out.println("头像访问URL: " + avatarUrl);

            // 更新数据库中的头像路径
            boolean updateResult = userService.updateAvatar(userId, avatarUrl);
            if (!updateResult) {
                // 如果数据库更新失败，删除已保存的文件
                Files.deleteIfExists(filePath);
                return Result.error("头像上传失败，请重试");
            }

            System.out.println("头像上传成功");
            return Result.success(avatarUrl);

        } catch (IOException e) {
            System.out.println("头像上传时发生IO异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("头像上传失败：" + e.getMessage());
        } catch (Exception e) {
            System.out.println("头像上传时发生异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("头像上传失败，请重试");
        }
    }
}
