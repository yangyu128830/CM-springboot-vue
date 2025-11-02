package com.test.bigevent.service.impl;

import com.test.bigevent.mapper.UserMapper;
import com.test.bigevent.pojo.entity.User;
import com.test.bigevent.service.UserService;
import com.test.bigevent.utils.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.sql.Timestamp;
import com.test.bigevent.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserRepository userRepository;

    @Override
    public User findByUserName(String username) {
        User user=userMapper.findByUserName(username);
        return user;
    }

    @Override
    public void register(String username, String password, String phone) {
        // 先判断用户名是否已存在
        if (userMapper.findByUserName(username) != null) {
            throw new RuntimeException("用户已存在");
        }
        // 构建User对象
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setPassword(Md5Util.getMD5String(password));
        user.setCreateAt(new Timestamp(System.currentTimeMillis()));
        user.setEmail("");
        user.setNickname("");
        user.setAvatar("");
        user.setPhone(phone); // 设置手机号
        user.setIsSuperAdmin(false);
        user.setSex(2); // 默认保密
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        user.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        // 添加
        userMapper.add(user);
    }

    @Override
    public User findById(String userId) {
        return userRepository.findById(userId).orElse(null);
    }

    @Override
    public boolean updateUserInfo(User user) {
        try {
            System.out.println("收到前端数据: " + user);
            if (user.getCreateAt() == null && user.getUserId() != null) {
                User dbUser = userRepository.findById(user.getUserId()).orElse(null);
                System.out.println("查库结果 dbUser: " + dbUser);
                if (dbUser != null) {
                    user.setCreateAt(dbUser.getCreateAt());
                }
            }
            System.out.println("最终要保存的user: " + user);
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        try {
            System.out.println("=== changePassword 方法开始 ===");
            System.out.println("用户ID: " + userId);
            System.out.println("原密码: " + oldPassword);
            System.out.println("新密码: " + newPassword);
            
            // 根据用户ID查询用户
            User user = userRepository.findById(userId).orElse(null);
            System.out.println("查询到的用户: " + user);
            
            if (user == null) {
                System.out.println("用户不存在，返回false");
                return false;
            }
            
            // 验证原密码是否正确
            String encryptedOldPassword = Md5Util.getMD5String(oldPassword);
            System.out.println("加密后的原密码: " + encryptedOldPassword);
            System.out.println("数据库中的密码: " + user.getPassword());
            System.out.println("密码是否匹配: " + encryptedOldPassword.equals(user.getPassword()));
            
            if (!encryptedOldPassword.equals(user.getPassword())) {
                System.out.println("原密码错误，返回false");
                return false;
            }
            
            // 加密新密码
            String encryptedNewPassword = Md5Util.getMD5String(newPassword);
            System.out.println("加密后的新密码: " + encryptedNewPassword);
            
            // 更新密码
            user.setPassword(encryptedNewPassword);
            user.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            System.out.println("更新后的用户对象: " + user);
            
            // 保存到数据库
            userRepository.save(user);
            System.out.println("密码修改成功，返回true");
            return true;
        } catch (Exception e) {
            System.out.println("修改密码时发生异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateAvatar(String userId, String avatarUrl) {
        try {
            System.out.println("=== 更新头像开始 ===");
            System.out.println("用户ID: " + userId);
            System.out.println("头像URL: " + avatarUrl);

            int result = userMapper.updateAvatar(userId, avatarUrl);
            System.out.println("更新结果: " + result);

            return result > 0;
        } catch (Exception e) {
            System.out.println("更新头像时发生异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
