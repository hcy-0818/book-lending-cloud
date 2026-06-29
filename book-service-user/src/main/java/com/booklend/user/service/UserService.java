package com.booklend.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.dto.LoginDTO;
import com.booklend.common.dto.UserDTO;
import com.booklend.common.entity.User;

import java.util.Map;

public interface UserService {

    /**
     * 管理员登录
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 微信一键登录（首次登录自动注册）
     */
    Map<String, Object> wxLogin(String openid);

    /**
     * 修改个人信息
     */
    void updateInfo(UserDTO userDTO);

    /**
     * 根据用户ID获取个人信息
     */
    User getInfo(Long userId);

    /**
     * 分页查询用户列表
     */
    Page<User> list(Integer pageNum, Integer pageSize);

    /**
     * 逻辑删除用户
     */
    void deleteUser(Long id);

    /**
     * 管理员修改密码
     */
    void updateAdminPassword(Long adminId, String oldPassword, String newPassword);
}
