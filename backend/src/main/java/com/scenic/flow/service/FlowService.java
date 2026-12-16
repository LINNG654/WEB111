package com.scenic.flow.service;

import com.scenic.area.entity.Area;
import com.scenic.area.mapper.AreaMapper;
import com.scenic.common.BusinessException;
import com.scenic.flow.entity.FlowEvent;
import com.scenic.flow.mapper.FlowEventMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 客流模拟上报服务：
 * 1. 校验区域、方向（IN/OUT）与人数
 * 2. 更新区域当前人数（离开下限为 0）并写入 flow_event 流水
 */
@Service
public class FlowService {

    private final AreaMapper areaMapper;
    private final FlowEventMapper flowEventMapper;

    public FlowService(AreaMapper areaMapper,
                       FlowEventMapper flowEventMapper) {
        this.areaMapper = areaMapper;
        this.flowEventMapper = flowEventMapper;
    }

    public Area report(Long areaId, String type, Integer delta) {
        if (areaId == null) {
            throw new BusinessException(400, "请选择区域");
        }
        Area area = areaMapper.selectById(areaId);
        if (area == null) {
            throw new BusinessException(404, "区域不存在");
        }
        if (delta == null || delta <= 0) {
            throw new BusinessException(400, "变动人数必须为正整数");
        }
        String flowType = type == null ? "" : type.trim().toUpperCase();
        if (!"IN".equals(flowType) && !"OUT".equals(flowType)) {
            throw new BusinessException(400, "类型仅支持 IN 或 OUT");
        }

        // 1. 计算最新人数（OUT 下限保护为 0）
        int oldCount = area.getCurrentCount() == null ? 0 : area.getCurrentCount();
        int newCount = "IN".equals(flowType) ? oldCount + delta : Math.max(0, oldCount - delta);
        LocalDateTime now = LocalDateTime.now();

        // 2. 记录客流流水
        FlowEvent event = new FlowEvent();
        event.setAreaId(areaId);
        event.setType(flowType);
        event.setDelta(delta);
        event.setEventTime(now);
        flowEventMapper.insert(event);

        // 3. 更新区域表
        area.setCurrentCount(newCount);
        area.setUpdateTime(now);
        areaMapper.updateById(area);
        return area;
    }
}
