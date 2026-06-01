package com.xmy.studentwork.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.Role;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.ImportResultDTO;
import com.xmy.studentwork.entity.dto.UserDTO;
import com.xmy.studentwork.entity.excel.UserImportVO;
import com.xmy.studentwork.mapper.RoleMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.GeocodingService;
import com.xmy.studentwork.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final GeocodingService geocodingService;
    private final RoleMapper roleMapper;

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

        // 企业信息
        user.setCompanyCode(dto.getCompanyCode());
        user.setContactPerson(dto.getContactPerson());
        user.setCompanyDesc(dto.getCompanyDesc());
        user.setLicenseUrl(dto.getLicenseUrl());

        // 如果填写了企业地址，自动获取经纬度
        if (StrUtil.isNotBlank(dto.getCompanyAddress())) {
            user.setCompanyAddress(dto.getCompanyAddress());
            BigDecimal[] location = geocodingService.getLocation(dto.getCompanyAddress());
            if (location != null && location.length == 2) {
                user.setCompanyLongitude(location[0]);
                user.setCompanyLatitude(location[1]);
            }
        }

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

        // 企业信息
        user.setCompanyCode(dto.getCompanyCode());
        user.setContactPerson(dto.getContactPerson());
        user.setCompanyDesc(dto.getCompanyDesc());
        user.setLicenseUrl(dto.getLicenseUrl());

        // 如果填写了企业地址，自动获取经纬度
        if (StrUtil.isNotBlank(dto.getCompanyAddress())) {
            user.setCompanyAddress(dto.getCompanyAddress());
            BigDecimal[] location = geocodingService.getLocation(dto.getCompanyAddress());
            if (location != null && location.length == 2) {
                user.setCompanyLongitude(location[0]);
                user.setCompanyLatitude(location[1]);
            }
        }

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
        if (dto.getCompanyAddress() != null) {
            user.setCompanyAddress(dto.getCompanyAddress());

            // 自动获取经纬度
            BigDecimal[] location = geocodingService.getLocation(dto.getCompanyAddress());
            if (location != null && location.length == 2) {
                user.setCompanyLongitude(location[0]);
                user.setCompanyLatitude(location[1]);
            }
        }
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultDTO importUsers(InputStream inputStream) throws IOException {
        ImportResultDTO result = new ImportResultDTO();

        // 1. 读取Excel文件
        List<UserImportVO> importList;
        try {
            importList = EasyExcel.read(inputStream)
                    .head(UserImportVO.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            log.error("读取Excel文件失败", e);
            result.addFail("Excel文件格式错误，请使用标准模板");
            return result;
        }

        if (importList == null || importList.isEmpty()) {
            result.addFail("Excel文件为空");
            return result;
        }

        // 2. 预加载所有角色
        List<Role> roles = roleMapper.selectList(null);
        Map<String, Long> roleMap = roles.stream()
                .collect(Collectors.toMap(Role::getName, Role::getId));

        // 3. 逐行处理
        int rowNum = 1; // Excel行号从1开始（不含表头）
        for (UserImportVO vo : importList) {
            rowNum++;
            try {
                // 校验必填字段
                if (StrUtil.isBlank(vo.getUsername())) {
                    result.addFail("第" + rowNum + "行：用户名不能为空");
                    continue;
                }
                if (StrUtil.isBlank(vo.getRealName())) {
                    result.addFail("第" + rowNum + "行：真实姓名不能为空");
                    continue;
                }
                if (StrUtil.isBlank(vo.getRoleName())) {
                    result.addFail("第" + rowNum + "行：角色不能为空");
                    continue;
                }

                // 校验用户名是否已存在
                Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, vo.getUsername()));
                if (count > 0) {
                    result.addFail("第" + rowNum + "行：用户名 [" + vo.getUsername() + "] 已存在");
                    continue;
                }

                // 获取角色ID
                Long roleId = roleMap.get(vo.getRoleName());
                if (roleId == null) {
                    result.addFail("第" + rowNum + "行：角色 [" + vo.getRoleName() + "] 不存在，请使用：学生/教师/企业/管理员");
                    continue;
                }

                // 创建用户
                User user = new User();
                user.setUsername(vo.getUsername());
                user.setRealName(vo.getRealName());
                user.setMobile(vo.getMobile());
                user.setRoleId(roleId);
                user.setCollegeName(vo.getCollegeName());
                user.setMajorName(vo.getMajorName());
                user.setClassName(vo.getClassName());

                // 设置密码
                String rawPwd = StrUtil.isBlank(vo.getPassword()) ? "123456" : vo.getPassword();
                user.setPassword(passwordEncoder.encode(rawPwd));
                user.setStatus(1);

                userMapper.insert(user);
                result.addSuccess();

            } catch (Exception e) {
                log.error("导入第{}行失败", rowNum, e);
                result.addFail("第" + rowNum + "行：导入失败 - " + e.getMessage());
            }
        }

        return result;
    }

    @Override
    public void downloadImportTemplate(jakarta.servlet.http.HttpServletResponse response) throws IOException {
        // 创建模板数据
        List<UserImportVO> templateList = new ArrayList<>();

        // 添加示例数据
        UserImportVO example1 = new UserImportVO();
        example1.setUsername("2021001");
        example1.setRealName("张三");
        example1.setMobile("13800138001");
        example1.setRoleName("学生");
        example1.setCollegeName("计算机学院");
        example1.setMajorName("软件工程");
        example1.setClassName("软工2213");
        example1.setPassword("123456");
        templateList.add(example1);

        UserImportVO example2 = new UserImportVO();
        example2.setUsername("T001");
        example2.setRealName("李老师");
        example2.setMobile("13900139001");
        example2.setRoleName("教师");
        example2.setCollegeName("计算机学院");
        example2.setPassword("123456");
        templateList.add(example2);

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("用户导入模板", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 写入Excel
        EasyExcel.write(response.getOutputStream(), UserImportVO.class)
                .sheet("用户列表")
                .doWrite(templateList);
    }

    @Override
    public void exportUsers(jakarta.servlet.http.HttpServletResponse response) throws IOException {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>()
                .select(User.class, info -> !info.getColumn().equals("password"))
                .orderByDesc(User::getCreateTime));

        Map<Long, String> roleNameMap = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(Role::getId, Role::getName));

        List<com.xmy.studentwork.entity.excel.UserExportVO> exportList = users.stream().map(user -> {
            com.xmy.studentwork.entity.excel.UserExportVO vo = new com.xmy.studentwork.entity.excel.UserExportVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setRealName(user.getRealName());
            vo.setMobile(user.getMobile());
            vo.setRoleName(roleNameMap.getOrDefault(user.getRoleId(), "未知"));
            vo.setStatusName(user.getStatus() != null && user.getStatus() == 1 ? "正常" : "禁用");
            vo.setCollegeName(user.getCollegeName());
            vo.setMajorName(user.getMajorName());
            vo.setClassName(user.getClassName());
            vo.setContactPerson(user.getContactPerson());
            vo.setCompanyAddress(user.getCompanyAddress());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).toList();

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("用户列表_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+",
                "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), com.xmy.studentwork.entity.excel.UserExportVO.class)
                .sheet("用户列表")
                .doWrite(exportList);
    }
}
