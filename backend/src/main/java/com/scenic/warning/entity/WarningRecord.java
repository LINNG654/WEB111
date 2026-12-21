package com.scenic.warning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 预警记录实体（对应 warning_record 表）
 */
@TableName("warning_record")
public class WarningRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long areaId;
    private String level;
    private Integer currentCount;
    private Integer thresholdValue;
    private Integer handled;
    private Long handlerId;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;

    /** 非数据库字段：联查填充区域名称，便于表格直接展示 */
    @TableField(exist = false)
    private String areaName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAreaId() { return areaId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public Integer getThresholdValue() { return thresholdValue; }
    public void setThresholdValue(Integer thresholdValue) { this.thresholdValue = thresholdValue; }

    public Integer getHandled() { return handled; }
    public void setHandled(Integer handled) { this.handled = handled; }

    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getHandleTime() { return handleTime; }
    public void setHandleTime(LocalDateTime handleTime) { this.handleTime = handleTime; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
}
