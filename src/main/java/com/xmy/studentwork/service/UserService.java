package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.UserDTO;

public interface UserService {

    /**
     * 分页查询用户
     */
    Page<User> getUserPage(Integer page, Integer size, String keyword);

    /**
     * 新增用户
     */
    void addUser(UserDTO dto);

    /**
     * 修改用户
     */
    void updateUser(Long id, UserDTO dto);

    /**
     * 删除用户
     */
    void removeUser(Long id);

    /**
     * 重置密码
     */
    void resetPassword(Long id);

    /**
     * 个人修改资料
     */
    void updateProfile(Long userId, com.xmy.studentwork.entity.dto.UpdateProfileDTO dto);

    /**
     * 个人修改密码
     */
    void changePassword(Long userId, com.xmy.studentwork.entity.dto.ChangePasswordDTO dto);

    /**
     * 获取用户信息
     */
    /**
     * 获取用户信息
     */
    User getUserById(Long id);

    /**
     * 更新用户状态
     */
    void updateUserStatus(com.xmy.studentwork.entity.dto.AdminUserStatusDTO dto);

    /**
     * 批量导入用户
     */
    com.xmy.studentwork.entity.dto.ImportResultDTO importUsers(java.io.InputStream inputStream) throws java.io.IOException;

    /**
     * 下载用户导入模板
     */
    void downloadImportTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 导出用户列表
     */
    void exportUsers(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;
}
