package com.scenic.stats.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.scenic.area.entity.Area;
import com.scenic.area.mapper.AreaMapper;
import com.scenic.flow.entity.FlowEvent;
import com.scenic.flow.mapper.FlowEventMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 统计分析服务：
 * 1. 近 N 天进出园人数趋势（直接汇总 flow_event 流水表，无数据补 0）
 * 2. 区域当前人数排行 TOP N（直接按 area.current_count 降序）
 */
@Service
public class StatsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final FlowEventMapper flowEventMapper;
    private final AreaMapper areaMapper;

    public StatsService(FlowEventMapper flowEventMapper, AreaMapper areaMapper) {
        this.flowEventMapper = flowEventMapper;
        this.areaMapper = areaMapper;
    }

    /** 近 N 天（默认 7 天）每天进入/离开总人数趋势 */
    public Map<String, Object> trend(Long areaId, int days) {
        int n = days;
        LocalDate today = LocalDate.now();
        LocalDate startDay = today.minusDays(n - 1L);
        LocalDateTime startTime = startDay.atStartOfDay();

        LambdaQueryWrapper<FlowEvent> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(FlowEvent::getEventTime, startTime);
        if (areaId != null) {
            wrapper.eq(FlowEvent::getAreaId, areaId);
        }
        List<FlowEvent> events = flowEventMapper.selectList(wrapper);

        Map<LocalDate, Integer> inMap = new HashMap<>();
        Map<LocalDate, Integer> outMap = new HashMap<>();
        for (FlowEvent e : events) {
            if (e.getEventTime() == null || e.getDelta() == null) continue;
            LocalDate day = e.getEventTime().toLocalDate();
            if ("IN".equalsIgnoreCase(e.getType())) {
                inMap.merge(day, e.getDelta(), Integer::sum);
            } else if ("OUT".equalsIgnoreCase(e.getType())) {
                outMap.merge(day, e.getDelta(), Integer::sum);
            }
        }

        Set<LocalDate> activeDays = new TreeSet<>();
        activeDays.addAll(inMap.keySet());
        activeDays.addAll(outMap.keySet());
        List<String> dates = new ArrayList<>();
        List<Integer> inList = new ArrayList<>();
        List<Integer> outList = new ArrayList<>();
        for (LocalDate d : activeDays) {
            dates.add(d.format(DATE_FMT));
            inList.add(inMap.getOrDefault(d, 0));
            outList.add(outMap.getOrDefault(d, 0));
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("dates", dates);
        res.put("inCounts", inList);
        res.put("outCounts", outList);
        return res;
    }

    /** 区域当前在园人数排行（降序取前 topN） */
    public List<Map<String, Object>> ranking(int topN) {
        int limit = topN;
        List<Area> areas = areaMapper.selectList(
                new LambdaQueryWrapper<Area>().orderByDesc(Area::getCurrentCount)
        );
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, areas.size()); i++) {
            Area a = areas.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", a.getName());
            item.put("count", a.getCurrentCount() == null ? 0 : a.getCurrentCount());
            list.add(item);
        }
        return list;
    }
}
