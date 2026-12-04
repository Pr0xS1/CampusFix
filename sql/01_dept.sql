-- ============================================================
-- 校修通 CampusFix · 01 维修班组 dept
-- 执行顺序：1 / 7
-- 依赖：无
-- 说明：基础数据表，对应原 Tlias 的 dept，字段几乎不变
-- 注意：本脚本会 DROP 重建 dept 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `dept`;

CREATE TABLE `dept` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT           COMMENT '主键',
  `name`        VARCHAR(20)  NOT NULL                          COMMENT '班组名称',
  `sort`        INT          NOT NULL DEFAULT 0                COMMENT '排序号，越小越靠前',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='维修班组';


-- ------------------------------------------------------------
-- 初始化数据
-- ------------------------------------------------------------
INSERT INTO `dept` (`id`, `name`, `sort`) VALUES
  (1, '水电组',     1),
  (2, '网络组',     2),
  (3, '多媒体组',   3),
  (4, '门窗木工组', 4),
  (5, '空调暖通组', 5);


-- ------------------------------------------------------------
-- 校验
-- ------------------------------------------------------------
SELECT `id`, `name`, `sort` FROM `dept` ORDER BY `sort`;
