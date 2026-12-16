package com.scenic.area.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scenic.area.entity.Area;
import com.scenic.area.mapper.AreaMapper;
import com.scenic.common.BusinessException;
import com.scenic.common.LevelUtil;
import com.scenic.common.PageResult;
import com.scenic.warning.entity.WarningRecord;
import com.scenic.warning.mapper.WarningRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 区域管理服务：分页搜索、实时列表、增删改与阈值配置
 */
@Service
public class AreaService {

    private final AreaMapper areaMapper;
    private final WarningRecordMapper warningMapper;

    public AreaService(AreaMapper areaMapper, WarningRecordMapper warningMapper) {
        this.areaMapper = areaMapper;
        this.warningMapper = warningMapper;
    }

    /** 区域分页查询（按名称模糊搜索、更新时间倒序） */
    public PageResult<Area> page(int page, int size, String name) {
        LambdaQueryWrapper<Area> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Area::getName, name.trim());
        }
        wrapper.orderByDesc(Area::getUpdateTime);

        Page<Area> result = areaMapper.selectPage(new Page<>(Math.max(1, page), Math.max(1, size)), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /** 公开查询：获取全部区域实时状态，供前端定时轮询 */
    public List<Area> listRealtime() {
        return areaMapper.selectList(
                new LambdaQueryWrapper<Area>().orderByDesc(Area::getUpdateTime)
        );
    }

    /** 新增区域 */
    public Area create(Area req) {
        String name = checkName(req.getName());
        checkThresholds(req.getCrowdThreshold(), req.getOverloadThreshold());

        Long exist = areaMapper.selectCount(new LambdaQueryWrapper<Area>().eq(Area::getName, name));
        if (exist != null && exist > 0) {
            throw new BusinessException(400, "区域名称已存在");
        }

        Area area = new Area();
        area.setName(name);
        area.setDescription(req.getDescription());
        area.setCurrentCount(0);
        area.setCrowdThreshold(req.getCrowdThreshold());
        area.setOverloadThreshold(req.getOverloadThreshold());
        area.setLevel(LevelUtil.NORMAL);
        area.setUpdateTime(LocalDateTime.now());
        areaMapper.insert(area);
        return area;
    }

    /** 编辑区域信息与阈值 */
    public Area update(Long id, Area req) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException(404, "区域不存在");
        }
        String name = checkName(req.getName());
        checkThresholds(req.getCrowdThreshold(), req.getOverloadThreshold());

        Long dup = areaMapper.selectCount(
                new LambdaQueryWrapper<Area>().eq(Area::getName, name).ne(Area::getId, id)
        );
        if (dup != null && dup > 0) {
            throw new BusinessException(400, "区域名称已存在");
        }

        area.setName(name);
        area.setDescription(req.getDescription());
        area.setCrowdThreshold(req.getCrowdThreshold());
        area.setOverloadThreshold(req.getOverloadThreshold());
        refreshLevelAndWarn(area);
        areaMapper.updateById(area);
        return area;
    }

    /** 单独配置拥挤/超载阈值 */
    public Area updateThreshold(Long id, Integer crowdThreshold, Integer overloadThreshold) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException(404, "区域不存在");
        }
        checkThresholds(crowdThreshold, overloadThreshold);

        area.setCrowdThreshold(crowdThreshold);
        area.setOverloadThreshold(overloadThreshold);
        refreshLevelAndWarn(area);
        areaMapper.updateById(area);
        return area;
    }

    /** 删除区域（若存在未处理预警则拦截） */
    public void delete(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException(404, "区域不存在");
        }
        Long pending = warningMapper.selectCount(
                new LambdaQueryWrapper<WarningRecord>()
                        .eq(WarningRecord::getAreaId, id)
                        .eq(WarningRecord::getHandled, 0)
        );
        if (pending != null && pending > 0) {
            throw new BusinessException(400, "该区域存在未处理预警，请先处理后再删除");
        }
        areaMapper.deleteById(id);
    }

    /** 阈值变动后重算等级，若等级升至拥挤/超载则补充一条预警记录 */
    private void refreshLevelAndWarn(Area area) {
        int count = area.getCurrentCount() == null ? 0 : area.getCurrentCount();
        String oldLevel = area.getLevel();
        String newLevel = LevelUtil.compute(count, area.getCrowdThreshold(), area.getOverloadThreshold());
        LocalDateTime now = LocalDateTime.now();
        area.setLevel(newLevel);
        area.setUpdateTime(now);

        if (!newLevel.equals(oldLevel) && (LevelUtil.CROWDED.equals(newLevel) || LevelUtil.OVERLOAD.equals(newLevel))) {
            WarningRecord w = new WarningRecord();
            w.setAreaId(area.getId());
            w.setLevel(newLevel);
            w.setCurrentCount(count);
            w.setThresholdValue(LevelUtil.thresholdOf(newLevel, area.getCrowdThreshold(), area.getOverloadThreshold()));
            w.setHandled(0);
            w.setCreateTime(now);
            warningMapper.insert(w);
        }
    }

    private String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException(400, "区域名称不能为空");
        }
        return name.trim();
    }

    private void checkThresholds(Integer crowd, Integer overload) {
        if (crowd == null || crowd <= 0 || overload == null || overload <= 0) {
            throw new BusinessException(400, "阈值必须为正整数");
        }
        if (overload <= crowd) {
            throw new BusinessException(400, "超载阈值必须大于拥挤阈值");
        }
    }
}
