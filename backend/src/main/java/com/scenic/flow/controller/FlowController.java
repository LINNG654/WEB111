package com.scenic.flow.controller;

import com.scenic.area.entity.Area;
import com.scenic.common.Result;
import com.scenic.flow.service.FlowService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 客流模拟上报接口（替代硬件传感器，供管理端现场模拟演示）
 */
@RestController
@RequestMapping("/api/flow")
public class FlowController {

    private final FlowService flowService;

    public FlowController(FlowService flowService) {
        this.flowService = flowService;
    }

    @PostMapping("/report")
    public Result<Area> report(@RequestBody Map<String, Object> body) {
        Long areaId = body.get("areaId") == null ? null : Long.valueOf(body.get("areaId").toString());
        String type = body.get("type") == null ? null : body.get("type").toString();
        Integer delta = body.get("delta") == null ? null : Integer.valueOf(body.get("delta").toString());
        return Result.ok(flowService.report(areaId, type, delta));
    }
}
