package com.test.bigevent.pojo.dto;

import lombok.Getter;

// 添加用于JSON登录的DTO类
@Getter
public class LoginDTO {
    private String username;
    private String password;

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
