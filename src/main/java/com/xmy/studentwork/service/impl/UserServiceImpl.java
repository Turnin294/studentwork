package com.xmy.studentwork.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.UserDTO;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<User> getUserPage(Integer page, Integer size, String keyword) {
        Page<User> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(User::getUsername, keyword)
                    .or()
                    .like(User::getRealName, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        // 不返回密码字段
        wrapper.select(User.class, info -> !info.getColumn().equals("password"));
        return userMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserDTO dto) {
        // 校验用户名是否存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setMobile(dto.getMobile());
        user.setRoleId(dto.getRoleId());

        String rawPwd = StrUtil.isBlank(dto.getPassword()) ? "123456" : dto.getPassword();
        user.setPassword(passwordEncoder.encode(rawPwd));
        user.setStatus(1);

        user.setCollegeName(dto.getCollegeName());
        user.setMajorName(dto.getMajorName());
        user.setClassName(dto.getClassName());

        userMapper.insert(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 如果修改了用户名，要查重 (排除自己)
        if (!user.getUsername().equals(dto.getUsername())) {
            Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, dto.getUsername())
                    .ne(User::getId, id));
            if (count > 0) {
                throw new IllegalArgumentException("用户名已存在");
            }
        }

        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setMobile(dto.getMobile());
        user.setRoleId(dto.getRoleId());

        if (StrUtil.isNotBlank(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        user.setCollegeName(dto.getCollegeName());
        user.setMajorName(dto.getMajorName());
        user.setClassName(dto.getClassName());

        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, com.xmy.studentwork.entity.dto.UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setRealName(dto.getRealName());
        user.setMobile(dto.getMobile());
        // 更新简历
        if (dto.getResumeUrl() != null) {
            user.setResumeUrl(dto.getResumeUrl());
        }

        // 更新企业信息
        if (dto.getCompanyCode() != null)
            user.setCompanyCode(dto.getCompanyCode());
        if (dto.getContactPerson() != null)
            user.setContactPerson(dto.getContactPerson());
        if (dto.getCompanyAddress() != null)
            user.setCompanyAddress(dto.getCompanyAddress());
        if (dto.getCompanyDesc() != null)
            user.setCompanyDesc(dto.getCompanyDesc());
        if (dto.getLicenseUrl() != null)
            user.setLicenseUrl(dto.getLicenseUrl());

        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, com.xmy.studentwork.entity.dto.ChangePasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        // 校验旧密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }
        // 设置新密码
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null); // 脱敏
        }
        return user;
    }

    @Override
    public void updateUserStatus(com.xmy.studentwork.entity.dto.AdminUserStatusDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
    }
}
