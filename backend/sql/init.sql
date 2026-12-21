-- ============================================================
-- 景区游客量智慧管理系统 - MySQL 8.x 建表与初始化数据脚本
-- 使用方式：在 Navicat / DataGrip / MySQL 命令行直接执行本脚本即可
-- 共 4 张核心表：sys_user、area、flow_event、warning_record
-- ============================================================

CREATE DATABASE IF NOT EXISTS scenic_flow
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE scenic_flow;

-- 1. 用户表（演示使用基础明文密码，便于答辩查看与排查）
DROP TABLE IF EXISTS warning_record;
DROP TABLE IF EXISTS flow_event;
DROP TABLE IF EXISTS area;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
  password    VARCHAR(100) NOT NULL COMMENT '登录密码',
  role        VARCHAR(20)  NOT NULL DEFAULT 'TOURIST' COMMENT '角色：ADMIN / TOURIST',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 2. 景区区域表
CREATE TABLE area (
  id                 BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '区域ID',
  name               VARCHAR(100) NOT NULL UNIQUE COMMENT '区域名称',
  description        VARCHAR(500) DEFAULT NULL COMMENT '区域描述',
  current_count      INT          NOT NULL DEFAULT 0 COMMENT '当前在园人数',
  crowd_threshold    INT          NOT NULL COMMENT '拥挤阈值',
  overload_threshold INT          NOT NULL COMMENT '超载阈值',
  level              VARCHAR(20)  NOT NULL DEFAULT 'NORMAL' COMMENT '拥挤等级：NORMAL/CROWDED/OVERLOAD',
  update_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区区域表';

-- 3. 人数变动流水表（记录每次模拟上报的进/出人数，也用于近7天趋势统计）
CREATE TABLE flow_event (
  id         BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '流水ID',
  area_id    BIGINT      NOT NULL COMMENT '所属区域ID',
  type       VARCHAR(10) NOT NULL COMMENT '事件类型：IN 进入 / OUT 离开',
  delta      INT         NOT NULL COMMENT '变动人数（正整数）',
  event_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  INDEX idx_flow_area_time (area_id, event_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人数变动流水表';

-- 4. 预警记录表（等级变为 CROWDED 或 OVERLOAD 时自动写入）
CREATE TABLE warning_record (
  id              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '预警ID',
  area_id         BIGINT      NOT NULL COMMENT '所属区域ID',
  level           VARCHAR(20) NOT NULL COMMENT '预警等级：CROWDED / OVERLOAD',
  current_count   INT         NOT NULL COMMENT '触发时人数',
  threshold_value INT         NOT NULL COMMENT '触发时对应阈值',
  handled         TINYINT     NOT NULL DEFAULT 0 COMMENT '是否处理：0未处理 1已处理',
  handler_id      BIGINT      DEFAULT NULL COMMENT '处理人ID',
  create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  handle_time     DATETIME    DEFAULT NULL COMMENT '处理时间',
  INDEX idx_warn_area_handled (area_id, handled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拥挤预警记录表';

