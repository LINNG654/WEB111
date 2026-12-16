package com.scenic.auth.controller;

import com.scenic.auth.entity.SysUser;
import com.scenic.auth.service.AuthService;
import com.scenic.common.BusinessException;
import com.scenic.common.Result;
import com.scenic.config.LoginInterceptor;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口：基于 HttpSession 的登录、退出与当前用户查询
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 登录：校验通过后将用户信息存入 HttpSession */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username");
        String password = body.get("password");
        SysUser user = authService.login(username, password);
        session.setAttribute(LoginInterceptor.SESSION_USER_KEY, user);
        return Result.ok(user);
    }

    /** 退出登录：销毁当前 Session */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    /** 获取当前已登录用户信息 */
    @GetMapping("/me")
    public Result<SysUser> me(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute(LoginInterceptor.SESSION_USER_KEY);
        if (user == null) {
            throw new BusinessException(401, "未登录，请先登录");
        }
        return Result.ok(user);
    }
}
