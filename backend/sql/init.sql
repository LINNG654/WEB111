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

-- ============================================================
-- 初始化演示数据
-- ============================================================

-- 默认账号：管理员 admin/admin123，游客 tourist/tourist123
INSERT INTO sys_user (username, password, role, status) VALUES
('admin',   'admin123',   'ADMIN',   1),
('tourist', 'tourist123', 'TOURIST', 1);

-- 6 个示例景区区域（覆盖 正常 / 拥挤 / 超载 三种状态）
INSERT INTO area (name, description, current_count, crowd_threshold, overload_threshold, level, update_time) VALUES
('云海索道入口', '乘坐索道上山的主要通道，上午客流集中', 180, 200, 350, 'NORMAL',   NOW()),
('玻璃栈道',     '网红玻璃栈道观景平台，瞬时承载有限',   210, 150, 250, 'CROWDED',  NOW()),
('古镇水街',     '古镇核心水街商区，节假日人流密集',     520, 300, 500, 'OVERLOAD', NOW()),
('山顶观景台',   '海拔最高观景点，可俯瞰景区全景',       95,  120, 200, 'NORMAL',   NOW()),
('森林步道',     '林间徒步路线，环境清幽舒适',           140, 180, 300, 'NORMAL',   NOW()),
('花海广场',     '四季花海主题广场，拍照打卡热门点',     265, 250, 400, 'CROWDED',  NOW());

-- 近 7 天演示客流流水（用于统计分析折线图展示）
INSERT INTO flow_event (area_id, type, delta, event_time) VALUES
(1, 'IN',  120, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 'OUT',  40, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(2, 'IN',  160, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 'IN',  280, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 'OUT',  90, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, 'IN',   95, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 'IN',  210, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(2, 'IN',  190, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(2, 'OUT',  60, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(3, 'IN',  350, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 'IN',  140, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 'OUT',  45, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(6, 'IN',  230, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'IN',  175, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'OUT',  70, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 'IN',  240, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 'IN',  420, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 'OUT', 110, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(6, 'IN',  265, NOW()),
(2, 'IN',  210, NOW()),
(3, 'IN',  520, NOW()),
(3, 'OUT',  80, NOW());

-- 演示预警记录（3 条未处理 + 1 条已处理）
INSERT INTO warning_record (area_id, level, current_count, threshold_value, handled, handler_id, create_time, handle_time) VALUES
(2, 'CROWDED',  210, 150, 0, NULL, DATE_SUB(NOW(), INTERVAL 25 MINUTE), NULL),
(3, 'OVERLOAD', 520, 500, 0, NULL, DATE_SUB(NOW(), INTERVAL 15 MINUTE), NULL),
(6, 'CROWDED',  265, 250, 0, NULL, DATE_SUB(NOW(), INTERVAL 10 MINUTE), NULL),
(1, 'CROWDED',  220, 200, 1, 1,    DATE_SUB(NOW(), INTERVAL 1 DAY),     DATE_SUB(NOW(), INTERVAL 23 HOUR));
