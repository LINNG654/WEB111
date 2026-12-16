package com.scenic.area.controller;

import com.scenic.area.entity.Area;
import com.scenic.area.service.AreaService;
import com.scenic.common.PageResult;
import com.scenic.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 区域管理接口
 */
@RestController
@RequestMapping("/api/area")
public class AreaController {

    private final AreaService areaService;

    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    /** 公开接口：获取全部区域实时状态（游客看板 / 管理看板定时轮询调用） */
    @GetMapping("/realtime")
    public Result<List<Area>> realtime() {
        return Result.ok(areaService.listRealtime());
    }

    /** 管理员：区域分页查询 */
    @GetMapping("/page")
    public Result<PageResult<Area>> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String name) {
        return Result.ok(areaService.page(page, size, name));
    }

    /** 管理员：新增区域 */
    @PostMapping
    public Result<Area> create(@RequestBody Area req) {
        return Result.ok(areaService.create(req));
    }

    /** 管理员：编辑区域 */
    @PutMapping("/{id}")
    public Result<Area> update(@PathVariable Long id, @RequestBody Area req) {
        return Result.ok(areaService.update(id, req));
    }

    /** 管理员：单独配置阈值 */
    @PutMapping("/{id}/threshold")
    public Result<Area> updateThreshold(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return Result.ok(areaService.updateThreshold(
                id,
                body.get("crowdThreshold"),
                body.get("overloadThreshold")
        ));
    }

    /** 管理员：删除区域 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        areaService.delete(id);
        return Result.ok();
    }
}
