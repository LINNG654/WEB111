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
 * 基础 Session 登录与角色拦截器：
 * 1. 检查 HttpSession 中是否存在 loginUser，未登录返回 401
 * 2. 管理端接口检查角色是否为 ADMIN，非管理员返回 403
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_KEY = "loginUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);
        SysUser user = (session == null) ? null : (SysUser) session.getAttribute(SESSION_USER_KEY);
        if (user == null) {
            writeJson(response, 401, "未登录，请先登录");
            return false;
        }

        String uri = request.getRequestURI();
        if (isAdminApi(uri) && !"ADMIN".equals(user.getRole())) {
            writeJson(response, 403, "无权限访问，仅管理员可操作");
            return false;
        }
        return true;
    }

    /** 除 /api/auth/me 外，区域管理、人数上报、预警和统计接口均需 ADMIN 权限 */
    private boolean isAdminApi(String uri) {
        return uri.startsWith("/api/area")
                || uri.startsWith("/api/flow")
                || uri.startsWith("/api/warning")
                || uri.startsWith("/api/stats");
    }

    private void writeJson(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
