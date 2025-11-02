package com.test.bigevent.mapper;

import com.test.bigevent.pojo.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
@Mapper
public interface UserMapper {
    // 根据用户名查询用户信息
    @Select("select user_id as userId, create_at, username, password, email, nickname, avatar, phone, is_super_admin as isSuperAdmin, sex, created_at, updated_at from users where username =#{username}")
    User findByUserName(@Param("username") String username);
    //添加
    @Insert("insert into users(user_id, create_at, username, password, email, nickname, avatar, phone, is_super_admin, sex, created_at, updated_at) " +
            "values (#{userId}, #{createAt}, #{username}, #{password}, #{email}, #{nickname}, #{avatar}, #{phone}, #{isSuperAdmin}, #{sex}, #{createdAt}, #{updatedAt})")
    void add(User user);

    // 更新用户头像
    @Update("update users set avatar = #{avatar}, updated_at = now() where user_id = #{userId}")
    int updateAvatar(@Param("userId") String userId, @Param("avatar") String avatar);
}
