package com.scenic.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.scenic.auth.entity.SysUser;
import com.scenic.auth.mapper.SysUserMapper;
import com.scenic.common.BusinessException;
import org.springframework.stereotype.Service;

/**
 * 认证服务：校验用户名密码并返回用户信息
 */
@Service
public class AuthService {

    private final SysUserMapper userMapper;

    public AuthService(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public SysUser login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new BusinessException(400, "请输入账号和密码");
        }

        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username.trim())
        );
        if (user == null || !password.equals(user.getPassword())) {
            throw new BusinessException(400, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(400, "该账号已被禁用");
        }
        return user;
    }
}
