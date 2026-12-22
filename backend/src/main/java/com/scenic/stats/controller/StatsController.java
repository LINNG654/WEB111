package com.scenic.stats.controller;

import com.scenic.common.Result;
import com.scenic.stats.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口（供前端 ECharts 折线图与柱状图调用）
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(
            @RequestParam(required = false) Long areaId,
            @RequestParam(defaultValue = "7") int days) {
        return Result.ok(statsService.trend(areaId, days));
    }

    @GetMapping("/ranking")
    public Result<List<Map<String, Object>>> ranking(
            @RequestParam(defaultValue = "10") int topN) {
        return Result.ok(statsService.ranking(topN));
    }
}
