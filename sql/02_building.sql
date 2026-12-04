-- ============================================================
-- 校修通 CampusFix · 02 楼宇 building
-- 执行顺序：2 / 7
-- 依赖：无
-- 说明：原项目没有此表，为“校园报修”情景新增
--       报修位置 = 楼宇 + 具体位置，形成两级结构
-- 注意：本脚本会 DROP 重建 building 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `building`;

CREATE TABLE `building` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT           COMMENT '主键',
  `name`        VARCHAR(30)  NOT NULL                          COMMENT '楼宇名称',
  `code`        VARCHAR(20)           DEFAULT NULL             COMMENT '楼宇编号，如 A1',
  `campus`      VARCHAR(20)           DEFAULT NULL             COMMENT '所属校区',
  `floors`      TINYINT               DEFAULT NULL             COMMENT '楼层数',
  `status`      TINYINT      NOT NULL DEFAULT 1                COMMENT '1启用 0停用（停用后报修下拉不显示）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_building_name` (`name`),
  KEY `idx_building_campus` (`campus`),
  KEY `idx_building_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='楼宇';


-- ------------------------------------------------------------
-- 初始化数据
-- ------------------------------------------------------------
INSERT INTO `building` (`id`, `name`, `code`, `campus`, `floors`, `status`) VALUES
  (1, '1号教学楼',   'A1', '东校区', 6, 1),
  (2, '2号教学楼',   'A2', '东校区', 6, 1),
  (3, '图书馆',      'B1', '东校区', 8, 1),
  (4, '实验楼',      'C1', '西校区', 5, 1),
  (5, '学生公寓3栋', 'D3', '西校区', 7, 1),
  (6, '体育馆',      'E1', '西校区', 3, 0);


-- ------------------------------------------------------------
-- 校验
-- ------------------------------------------------------------
SELECT `id`, `name`, `code`, `campus`, `floors`,
       CASE `status` WHEN 1 THEN '启用' ELSE '停用' END AS `status_desc`
FROM `building` ORDER BY `id`;
