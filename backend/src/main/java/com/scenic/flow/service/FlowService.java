package com.scenic.flow.service;

import com.scenic.area.entity.Area;
import com.scenic.area.mapper.AreaMapper;
import com.scenic.common.BusinessException;
import com.scenic.common.LevelUtil;
import com.scenic.flow.entity.FlowEvent;
import com.scenic.flow.mapper.FlowEventMapper;
import com.scenic.warning.entity.WarningRecord;
import com.scenic.warning.mapper.WarningRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 客流模拟上报服务：
 * 1. 校验区域、方向（IN/OUT）与人数
 * 2. 更新区域当前人数（离开下限为 0）并写入 flow_event 流水
 * 3. 重算拥挤等级，若等级变化且达到拥挤/超载则自动生成预警记录
 */
@Service
public class FlowService {

    private final AreaMapper areaMapper;
    private final FlowEventMapper flowEventMapper;
    private final WarningRecordMapper warningMapper;

    public FlowService(AreaMapper areaMapper,
                       FlowEventMapper flowEventMapper,
                       WarningRecordMapper warningMapper) {
        this.areaMapper = areaMapper;
        this.flowEventMapper = flowEventMapper;
        this.warningMapper = warningMapper;
    }

    @Transactional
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

        // 3. 重算等级；若等级发生变化且进入拥挤/超载状态，生成预警记录
        String oldLevel = area.getLevel();
        String newLevel = LevelUtil.compute(newCount, area.getCrowdThreshold(), area.getOverloadThreshold());
        if (!newLevel.equals(oldLevel)
                && (LevelUtil.CROWDED.equals(newLevel) || LevelUtil.OVERLOAD.equals(newLevel))) {
            WarningRecord warning = new WarningRecord();
            warning.setAreaId(areaId);
            warning.setLevel(newLevel);
            warning.setCurrentCount(newCount);
            warning.setThresholdValue(LevelUtil.thresholdOf(newLevel, area.getCrowdThreshold(), area.getOverloadThreshold()));
            warning.setHandled(0);
            warning.setCreateTime(now);
            warningMapper.insert(warning);
        }

        // 4. 更新区域表
        area.setCurrentCount(newCount);
        area.setLevel(newLevel);
        area.setUpdateTime(now);
        areaMapper.updateById(area);
        return area;
    }
}
