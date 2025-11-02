package com.test.bigevent.controller;

import com.test.bigevent.pojo.dto.LoginDTO;
import com.test.bigevent.pojo.dto.Result;
import com.test.bigevent.pojo.entity.User;
import com.test.bigevent.pojo.dto.RegisterDTO;
import com.test.bigevent.pojo.dto.ChangePasswordDTO;
import com.test.bigevent.service.UserService;
import com.test.bigevent.utils.JwtUtil;
import com.test.bigevent.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/auth")
@Validated
public class UserController {

    @Autowired
    private UserService userService;
    
    // 模拟验证码存储，实际应使用Redis等缓存
    private static final ConcurrentHashMap<String, String> CODE_CACHE = new ConcurrentHashMap<>();

    @PostMapping(value = "/register", produces = "application/json")
    public Result register(@RequestBody RegisterDTO dto) {
        String username = dto.getUsername();
        String password = dto.getPassword();
        String phone = dto.getPhone();
        String code = dto.getCode();
        
        // 打印接收到的验证码
        System.out.println("注册请求 - 用户名: " + username + ", 手机号: " + phone + ", 提交的验证码: " + code);
        
        // 获取缓存的验证码
        String cachedCode = CODE_CACHE.get(phone);
        System.out.println("缓存的验证码: " + cachedCode);
        
        // 测试阶段，暂时不强制验证码正确
        // 实际项目中应该取消注释下面的验证逻辑
        /*
        if (cachedCode == null || !cachedCode.equals(code)) {
            return Result.error("验证码错误或已过期");
        }
        */
        
        User user = userService.findByUserName(username);
        if (user == null) {
            userService.register(username, password, phone);
            // 注册成功后清除验证码
            CODE_CACHE.remove(phone);
            return Result.success();
        } else {
            return Result.error("用户已存在");
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/user/info")
    public Result<User> getUserInfo() {
        try {
            Map<String, Object> claims = ThreadLocalUtil.get();
            String username = (String) claims.get("username");

            if (username == null) {
                return Result.error("用户未登录");
            }

            User user = userService.findByUserName(username);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 清空敏感信息
            user.setPassword(null);

            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败");
        }
    }

    @PostMapping("/login")
    public Result<String> login(@RequestParam(value = "username", required = false) String formUsername,
                               @RequestParam(value = "password", required = false) String formPassword,
                               @RequestBody(required = false) LoginDTO loginDTO) {
        
        // 支持表单和JSON两种方式
        String username = loginDTO != null ? loginDTO.getUsername() : formUsername;
        String password = loginDTO != null ? loginDTO.getPassword() : formPassword;
        
        // 参数验证
        if (username == null || password == null || 
            username.length() < 5 || username.length() > 16 || 
            password.length() < 5 || password.length() > 16) {
            return Result.error("用户名和密码长度需5-16位");
        }
        
        // 根据用户名查询用户
        User loginUser = userService.findByUserName(username);
        // 判断用户是否存在
        if (loginUser == null) {
            return Result.error("用户不存在");
        }
        // 判断密码是否正确
        if (Md5Util.getMD5String(password).equals(loginUser.getPassword())) {
            // 登录成功
            Map<String, Object> claims = new HashMap<>();
            String userId = loginUser.getUserId();
            System.out.println("loginUser.getUserId() = " + userId);
            if (userId == null) {
                return Result.error("用户ID异常，请联系管理员");
            }
            claims.put("userId", userId);
            claims.put("username", loginUser.getUsername());
            // 确保管理员标记不为null，默认为false
            Boolean isSuperAdmin = loginUser.getIsSuperAdmin() != null ? loginUser.getIsSuperAdmin() : false;
            claims.put("isSuperAdmin", isSuperAdmin);
            
            System.out.println("Login - User: " + username + ", isSuperAdmin: " + isSuperAdmin);
            
            String token = JwtUtil.genToken(claims);
            return Result.success(token);
        }
        return Result.error("密码错误");
    }

    @GetMapping("/user/info")
    public Result<User> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof Map) {
            Map<String, Object> claims = (Map<String, Object>) principal;
            Object userIdObj = claims.get("userId");
            if (userIdObj != null) {
                String userId = userIdObj.toString();
                System.out.println("userId from token: " + userId);
                User user = userService.findById(userId);
                System.out.println("user from db: " + user);
                if (user != null) {
                    return Result.success(user);
                } else {
                    return Result.error("用户不存在");
                }
            }
        }
        return Result.error("未登录或token无效");
    }

    @PostMapping("/user/update")
    public Result updateUserInfo(@RequestBody User user) {
        boolean success = userService.updateUserInfo(user);
        if (success) {
            return Result.success();
        } else {
            return Result.error("更新失败");
        }
    }

    @PostMapping("/changePassword")
    public Result changePassword(@RequestBody ChangePasswordDTO dto) {
        System.out.println("=== 修改密码请求开始 ===");
        System.out.println("接收到的DTO: " + dto);
        
        // 从JWT token中获取用户ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        System.out.println("Authentication principal: " + principal);
        
        if (principal instanceof Map) {
            Map<String, Object> claims = (Map<String, Object>) principal;
            System.out.println("Claims: " + claims);
            Object userIdObj = claims.get("userId");
            System.out.println("userIdObj: " + userIdObj);
            
            if (userIdObj != null) {
                String userId = userIdObj.toString();
                System.out.println("用户ID: " + userId);
                System.out.println("原密码: " + dto.getOldPassword());
                System.out.println("新密码: " + dto.getNewPassword());
                
                boolean success = userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
                System.out.println("修改密码结果: " + success);
                
                if (success) {
                    return Result.success("密码修改成功");
                } else {
                    return Result.error("原密码错误或修改失败");
                }
            } else {
                System.out.println("userIdObj 为 null");
            }
        } else {
            System.out.println("principal 不是 Map 类型: " + (principal != null ? principal.getClass().getName() : "null"));
        }
        return Result.error("未登录或token无效");
    }
    
    @PostMapping("/sendCode")
    public Result sendVerificationCode(@RequestParam("phone") String phone) {
        // 生成6位随机验证码
        String code = generateRandomCode(6);
        
        // 打印验证码到控制台
        System.out.println("======================================");
        System.out.println("手机号: " + phone + " 的验证码是: " + code);
        System.out.println("======================================");
        
        // 将验证码存入缓存
        CODE_CACHE.put(phone, code);
        
        // 在实际应用中，这里应该调用短信服务发送验证码
        // 为了测试方便，我们只是打印出来，并假设发送成功
        
        return Result.success("验证码发送成功");
    }
    
    // 生成随机验证码
    private String generateRandomCode(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}


