package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.dto.LoginDTO;
import com.xmy.studentwork.entity.dto.RegisterDTO;
import com.xmy.studentwork.entity.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO loginDTO);

    /**
     * 学生注册
     */
    void register(RegisterDTO dto);
}
