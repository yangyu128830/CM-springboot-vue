package com.test.bigevent.service;

import com.test.bigevent.pojo.entity.User;

public interface UserService {
    User findByUserName(String username); // 根据用户名查询用户信息

    void register(String username, String password, String phone); // 注册用户，增加手机号

    User findById(String userId);

    boolean updateUserInfo(com.test.bigevent.pojo.entity.User user);

    boolean changePassword(String userId, String oldPassword, String newPassword); // 修改密码

    boolean updateAvatar(String userId, String avatarUrl); // 更新头像
}
