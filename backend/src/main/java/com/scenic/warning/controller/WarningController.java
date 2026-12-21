package com.scenic.warning.controller;

import com.scenic.auth.entity.SysUser;
import com.scenic.common.PageResult;
import com.scenic.common.Result;
import com.scenic.config.LoginInterceptor;
import com.scenic.warning.entity.WarningRecord;
import com.scenic.warning.service.WarningService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

/**
 * 预警管理接口（仅管理员可访问）
 */
@RestController
@RequestMapping("/api/warning")
public class WarningController {

    private final WarningService warningService;

    public WarningController(WarningService warningService) {
        this.warningService = warningService;
    }

    @GetMapping("/page")
    public Result<PageResult<WarningRecord>> page(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer handled,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(warningService.page(areaId, level, handled, startTime, endTime, page, size));
    }

    @PutMapping("/{id}/handle")
    public Result<WarningRecord> handle(@PathVariable Long id, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute(LoginInterceptor.SESSION_USER_KEY);
        Long handlerId = (user == null) ? null : user.getId();
        return Result.ok(warningService.handle(id, handlerId));
    }
}
