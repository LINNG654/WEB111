package com.scenic.config;

import com.scenic.auth.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 基础 Session 登录拦截器：检查 HttpSession 中是否存在 loginUser，未登录返回 401
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_KEY = "loginUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        SysUser user = (session == null) ? null : (SysUser) session.getAttribute(SESSION_USER_KEY);
        if (user == null) {
            writeJson(response, 401, "未登录，请先登录");
            return false;
        }
        return true;
    }

    private void writeJson(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
