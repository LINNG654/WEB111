package com.scenic.area.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 景区区域实体（对应 area 表）
 */
@TableName("area")
public class Area {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Integer currentCount;
    private Integer crowdThreshold;
    private Integer overloadThreshold;
    private String level;
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }

    public Integer getCrowdThreshold() { return crowdThreshold; }
    public void setCrowdThreshold(Integer crowdThreshold) { this.crowdThreshold = crowdThreshold; }

    public Integer getOverloadThreshold() { return overloadThreshold; }
    public void setOverloadThreshold(Integer overloadThreshold) { this.overloadThreshold = overloadThreshold; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
