package com.xmy.studentwork.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xmy.studentwork.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @org.apache.ibatis.annotations.Select("SELECT u.id FROM sys_user u " +
            "JOIN sys_role r ON u.role_id = r.id " +
            "WHERE r.code = #{roleCode} AND u.deleted = 0")
    java.util.List<Long> selectUserIdsByRoleCode(String roleCode);

    @org.apache.ibatis.annotations.Select("SELECT r.code FROM sys_user u " +
            "JOIN sys_role r ON u.role_id = r.id " +
            "WHERE u.id = #{userId}")
    String selectRoleCodeByUserId(Long userId);
}
