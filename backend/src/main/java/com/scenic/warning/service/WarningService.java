package com.scenic.warning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scenic.area.entity.Area;
import com.scenic.area.mapper.AreaMapper;
import com.scenic.common.BusinessException;
import com.scenic.common.PageResult;
import com.scenic.warning.entity.WarningRecord;
import com.scenic.warning.mapper.WarningRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预警记录服务：条件筛选分页查询 + 管理员一键处理
 */
@Service
public class WarningService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WarningRecordMapper warningMapper;
    private final AreaMapper areaMapper;

    public WarningService(WarningRecordMapper warningMapper, AreaMapper areaMapper) {
        this.warningMapper = warningMapper;
        this.areaMapper = areaMapper;
    }

    /** 预警分页查询（支持按区域、等级、处理状态、时间范围筛选） */
    public PageResult<WarningRecord> page(Long areaId, String level, Integer handled,
                                          String startTime, String endTime, int page, int size) {
        LambdaQueryWrapper<WarningRecord> wrapper = new LambdaQueryWrapper<>();
        if (areaId != null) {
            wrapper.eq(WarningRecord::getAreaId, areaId);
        }
        if (level != null && !level.isBlank()) {
            wrapper.eq(WarningRecord::getLevel, level.trim());
        }
        if (handled != null) {
            wrapper.eq(WarningRecord::getHandled, handled);
        }
        if (startTime != null && !startTime.isBlank()) {
            wrapper.ge(WarningRecord::getCreateTime, LocalDateTime.parse(startTime.trim(), FMT));
        }
        if (endTime != null && !endTime.isBlank()) {
            wrapper.le(WarningRecord::getCreateTime, LocalDateTime.parse(endTime.trim(), FMT));
        }
        wrapper.orderByDesc(WarningRecord::getCreateTime);

        Page<WarningRecord> result = warningMapper.selectPage(new Page<>(Math.max(1, page), Math.max(1, size)), wrapper);

        // 填充区域名称，便于表格显示
        Map<Long, String> areaNameMap = new HashMap<>();
        List<Area> allAreas = areaMapper.selectList(null);
        for (Area a : allAreas) {
            areaNameMap.put(a.getId(), a.getName());
        }
        for (WarningRecord w : result.getRecords()) {
            w.setAreaName(areaNameMap.getOrDefault(w.getAreaId(), "已删除区域"));
        }

        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /** 一键处理预警（不可重复处理） */
    public WarningRecord handle(Long id, Long handlerId) {
        WarningRecord record = warningMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(404, "预警记录不存在");
        }
        if (record.getHandled() != null && record.getHandled() == 1) {
            throw new BusinessException(400, "该预警已处理，请勿重复操作");
        }
        record.setHandled(1);
        record.setHandlerId(handlerId);
        record.setHandleTime(LocalDateTime.now());
        warningMapper.updateById(record);

        Area area = areaMapper.selectById(record.getAreaId());
        record.setAreaName(area == null ? "已删除区域" : area.getName());
        return record;
    }
}
