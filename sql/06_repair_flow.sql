-- ============================================================
-- 校修通 CampusFix · 06 处理流转记录 repair_flow
-- 执行顺序：6 / 7
-- 依赖：repair_order（repair_flow.order_id 引用 repair_order.id）
-- 说明：只 INSERT 不 UPDATE，历史不可篡改
--       主表存「当前状态」，本表存「怎么走到当前状态」
--       operator_name 冗余存储，员工改名或离职后历史记录仍然正确
-- 注意：本脚本会 DROP 重建 repair_flow 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `repair_flow`;

CREATE TABLE `repair_flow` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT       COMMENT '主键',
  `order_id`      BIGINT UNSIGNED NOT NULL                      COMMENT '报修单id',
  `action`        VARCHAR(20)  NOT NULL                         COMMENT 'SUBMIT/ASSIGN/ACCEPT/START/FINISH/CANCEL/APPRAISE',
  `from_status`   TINYINT               DEFAULT NULL            COMMENT '变更前状态，首次为 NULL',
  `to_status`     TINYINT      NOT NULL                         COMMENT '变更后状态',
  `operator_id`   INT UNSIGNED          DEFAULT NULL            COMMENT '操作人id',
  `operator_name` VARCHAR(20)           DEFAULT NULL            COMMENT '操作人姓名（冗余）',
  `content`       VARCHAR(300)          DEFAULT NULL            COMMENT '处理说明/取消原因/评价内容',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_flow_order` (`order_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='处理流转记录';


-- ------------------------------------------------------------
-- 初始化数据：与 05_repair_order.sql 的 10 条工单逐条对应
-- 共 31 条，时间必须递增，否则前端时间轴顺序会乱
-- ------------------------------------------------------------

-- 工单 1：已评价（完整闭环 6 步）
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (1, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                                '2026-11-13 09:12:00'),
  (1, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给陈杰（水电组）',                    '2026-11-13 09:40:00'),
  (1, 'ACCEPT',     1,  1, 7, '陈杰',       '已接单',                                  '2026-11-13 09:48:00'),
  (1, 'START',      1,  2, 7, '陈杰',       '已到达现场，检查下水管接口',              '2026-11-13 09:55:00'),
  (1, 'FINISH',     2,  3, 7, '陈杰',       '更换密封圈并做防水处理，试水无渗漏',      '2026-11-13 11:20:00'),
  (1, 'APPRAISE',   3,  5, 8, '张小雨',     '处理很快，师傅态度也好',                  '2026-11-13 11:35:00');

-- 工单 2：已完成（等评价）
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (2, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                                '2026-11-14 08:05:00'),
  (2, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给王芳（多媒体组）',                  '2026-11-14 08:20:00'),
  (2, 'ACCEPT',     1,  1, 3, '王芳',       '已接单',                                  '2026-11-14 08:30:00'),
  (2, 'START',      1,  2, 3, '王芳',       '已到达 205 教室',                         '2026-11-14 08:40:00'),
  (2, 'FINISH',     2,  3, 3, '王芳',       '更换 HDMI 线并重新调试，投影恢复正常',    '2026-11-14 10:05:00');

-- 工单 3：已取消（报修人撤销）
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (3, 'SUBMIT',   NULL, 0, 8, '张小雨', '提交报修',                                            '2026-11-15 19:30:00'),
  (3, 'CANCEL',     0,  4, 8, '张小雨', '已确认是个人物品卡住滑轨，不是门体故障，撤销报修',    '2026-11-15 19:52:00');

-- 工单 4：维修中
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (4, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                          '2026-11-16 10:20:00'),
  (4, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给赵磊（网络组）',              '2026-11-16 10:45:00'),
  (4, 'ACCEPT',     1,  1, 4, '赵磊',       '已接单',                            '2026-11-16 10:55:00'),
  (4, 'START',      1,  2, 4, '赵磊',       '已到达现场，正在排查配电线路',      '2026-11-16 11:05:00');

-- 工单 5：已派单
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (5, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                          '2026-11-17 14:00:00'),
  (5, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给周敏（空调暖通组）',          '2026-11-17 14:30:00');

-- 工单 6、7、8：待派单，只有提交一条
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (6, 'SUBMIT', NULL, 0, 8, '张小雨', '提交报修', '2026-11-18 08:40:00'),
  (7, 'SUBMIT', NULL, 0, 8, '张小雨', '提交报修', '2026-11-18 15:10:00'),
  (8, 'SUBMIT', NULL, 0, 8, '张小雨', '提交报修', '2026-11-19 09:12:00');

-- 工单 9：维修中
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (9, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                      '2026-11-19 11:00:00'),
  (9, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给孙涛（门窗木工组）',      '2026-11-19 11:20:00'),
  (9, 'ACCEPT',     1,  1, 5, '孙涛',       '已接单',                        '2026-11-19 11:30:00'),
  (9, 'START',      1,  2, 5, '孙涛',       '已到达器材室，检查升降电机',    '2026-11-19 11:40:00');

-- 工单 10：已完成
INSERT INTO `repair_flow` (`order_id`, `action`, `from_status`, `to_status`, `operator_id`, `operator_name`, `content`, `create_time`) VALUES
  (10, 'SUBMIT',   NULL, 0, 8, '张小雨',     '提交报修',                          '2026-11-19 16:20:00'),
  (10, 'ASSIGN',     0,  1, 1, '系统管理员', '指派给赵磊（网络组）',              '2026-11-19 16:40:00'),
  (10, 'ACCEPT',     1,  1, 4, '赵磊',       '已接单',                            '2026-11-19 16:50:00'),
  (10, 'START',      1,  2, 4, '赵磊',       '已到达电子阅览室',                  '2026-11-19 17:00:00'),
  (10, 'FINISH',     2,  3, 4, '赵磊',       '更换网线并重启交换机，两台电脑已恢复', '2026-11-19 17:50:00');


-- ------------------------------------------------------------
-- 校验 1：每张工单的流转条数
-- ------------------------------------------------------------
SELECT `order_id`, COUNT(*) AS `flow_count`,
       MIN(`create_time`) AS `first_time`, MAX(`create_time`) AS `last_time`
FROM `repair_flow`
GROUP BY `order_id`
ORDER BY `order_id`;

-- ------------------------------------------------------------
-- 校验 2：主表当前状态是否等于最后一条流转的 to_status
-- 结果应为 0 行，否则说明两边数据不一致
-- ------------------------------------------------------------
SELECT o.`id`, o.`status` AS `order_status`, f.`to_status` AS `last_flow_status`
FROM `repair_order` o
JOIN (
    SELECT `order_id`, `to_status`
    FROM `repair_flow` f1
    WHERE `create_time` = (SELECT MAX(`create_time`) FROM `repair_flow` f2 WHERE f2.`order_id` = f1.`order_id`)
) f ON f.`order_id` = o.`id`
WHERE o.`status` <> f.`to_status`;
