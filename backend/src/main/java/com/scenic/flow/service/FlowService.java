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
 * 1. 校验区域
 * 2. 更新区域当前人数并写入 flow_event 流水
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

        // 1. 计算最新人数
        int oldCount = area.getCurrentCount() == null ? 0 : area.getCurrentCount();
        int newCount = "IN".equals(type) ? oldCount + delta : oldCount - delta;
        LocalDateTime now = LocalDateTime.now();

        // 2. 记录客流流水
        FlowEvent event = new FlowEvent();
        event.setAreaId(areaId);
        event.setType(type);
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
