package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.LoginDTO;
import com.xmy.studentwork.entity.dto.RegisterDTO;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @Override
    public com.xmy.studentwork.entity.vo.LoginVO login(LoginDTO loginDTO) {
        // 1. 调用 Spring Security 的 AuthenticationManager 进行认证
        // 这会自动调用 UserDetailsServiceImpl.loadUserByUsername
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));

        // 2. 认证通过，生成 Token
        // 此时 authentication.getPrincipal() 已经是 UserDetails 了
        // 我们再查一次 DB 获取 User ID (或者改造 UserDetailsImpl 包含 ID)
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, loginDTO.getUsername()));

        // Fetch role code
        String roleCode = userMapper.selectRoleCodeByUserId(user.getId());
        String token = jwtUtils.createToken(user.getId(), user.getUsername(), roleCode);

        // 3. 构建返回信息
        return com.xmy.studentwork.entity.vo.LoginVO.builder()
                .token(token)
                .roleId(user.getRoleId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .build();
    }

    @Override
    public void register(RegisterDTO dto) {
        // 1. 查重
        User exist = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new IllegalArgumentException("该学号已被注册");
        }

        // 2. 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setMobile(dto.getMobile());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoleId(2L); // 默认注册为学生 (Role ID = 2)
        user.setStatus(1); // 启用

        userMapper.insert(user);
    }
}
