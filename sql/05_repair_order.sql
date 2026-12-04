-- ============================================================
-- 校修通 CampusFix · 05 报修单 repair_order
-- 执行顺序：5 / 7
-- 依赖：building、emp（逻辑依赖，无物理外键）
-- 说明：系统核心表，22 个字段
--       主表只存「当前状态」，处理过程全部记录在 repair_flow
--       唯一使用逻辑删除的表（is_deleted），因为报修记录是审计凭证
-- 注意：本脚本会 DROP 重建 repair_order 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `repair_order`;

CREATE TABLE `repair_order` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT     COMMENT '主键，超过 2^53 需序列化为 String',
  `order_no`       VARCHAR(32)  NOT NULL                        COMMENT '报修单号 BN202611190001',
  `reporter_name`  VARCHAR(20)  NOT NULL                        COMMENT '报修人姓名',
  `reporter_phone` VARCHAR(11)  NOT NULL                        COMMENT '联系电话',
  `reporter_type`  TINYINT      NOT NULL DEFAULT 1              COMMENT '1学生 2教职工 3其他',
  `building_id`    INT UNSIGNED NOT NULL                        COMMENT '楼宇id',
  `location`       VARCHAR(100) NOT NULL                        COMMENT '具体位置',
  `category`       TINYINT      NOT NULL                        COMMENT '1水电 2门窗 3多媒体 4网络 5空调 6其他',
  `urgency`        TINYINT      NOT NULL DEFAULT 1              COMMENT '1普通 2紧急',
  `description`    VARCHAR(500) NOT NULL                        COMMENT '故障描述',
  `images`         VARCHAR(1000)         DEFAULT NULL           COMMENT '现场照片相对路径，逗号分隔',
  `status`         TINYINT      NOT NULL DEFAULT 0              COMMENT '0待派单 1已派单 2维修中 3已完成 4已取消 5已评价',
  `handler_id`     INT UNSIGNED          DEFAULT NULL           COMMENT '处理人（维修工）id',
  `assign_time`    DATETIME              DEFAULT NULL           COMMENT '派单时间',
  `finish_time`    DATETIME              DEFAULT NULL           COMMENT '完工时间',
  `finish_images`  VARCHAR(1000)         DEFAULT NULL           COMMENT '完工照片相对路径，逗号分隔',
  `score`          TINYINT               DEFAULT NULL           COMMENT '评分 1-5',
  `remark`         VARCHAR(200)          DEFAULT NULL           COMMENT '评价内容',
  `creator_id`     INT UNSIGNED          DEFAULT NULL           COMMENT '提交人id',
  `is_deleted`     TINYINT      NOT NULL DEFAULT 0              COMMENT '0未删除 1已删除',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no`         (`order_no`),
  KEY `idx_order_status`           (`status`),
  KEY `idx_order_handler`          (`handler_id`),
  KEY `idx_order_building`         (`building_id`),
  KEY `idx_order_creator`          (`creator_id`),
  KEY `idx_order_create`           (`create_time`),
  KEY `idx_order_status_create`    (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='报修单';


-- ------------------------------------------------------------
-- 初始化数据（10 条，覆盖全部 6 个状态）
-- 时间分布在 11-13 ~ 11-19，保证近 7 日趋势图有数据
-- 报修人统一为 stu001 张小雨（emp.id = 8）
-- ------------------------------------------------------------
INSERT INTO `repair_order`
  (`id`, `order_no`, `reporter_name`, `reporter_phone`, `reporter_type`,
   `building_id`, `location`, `category`, `urgency`, `description`, `images`,
   `status`, `handler_id`, `assign_time`, `finish_time`, `finish_images`,
   `score`, `remark`, `creator_id`, `is_deleted`, `create_time`)
VALUES
  -- 5 已评价：完整闭环
  (1, 'BN202611130001', '张小雨', '13800000008', 1,
   1, '1号教学楼 3楼东侧男卫生间', 1, 1,
   '洗手池下水管接口渗水，地面已有积水，影响正常使用。',
   '/upload/order/2026/11/13/a1.jpg',
   5, 7, '2026-11-13 09:40:00', '2026-11-13 11:20:00',
   '/upload/order/2026/11/13/a2.jpg',
   5, '处理很快，师傅态度也好', 8, 0, '2026-11-13 09:12:00'),

  -- 3 已完成：等评价
  (2, 'BN202611140001', '张小雨', '13800000008', 1,
   2, '2号教学楼 205 教室', 3, 2,
   '投影仪开机无信号，切换 HDMI 也没有画面，上午第三节有公开课。',
   '/upload/order/2026/11/14/b1.jpg',
   3, 3, '2026-11-14 08:20:00', '2026-11-14 10:05:00',
   '/upload/order/2026/11/14/b2.jpg',
   NULL, NULL, 8, 0, '2026-11-14 08:05:00'),

  -- 4 已取消：报修人撤销，取消原因在 repair_flow 里
  (3, 'BN202611150001', '张小雨', '13800000008', 1,
   5, '学生公寓3栋 503', 2, 1,
   '阳台推拉门滑轮卡死，推不动。',
   NULL,
   4, NULL, NULL, NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-15 19:30:00'),

  -- 2 维修中
  (4, 'BN202611160001', '张小雨', '13800000008', 1,
   3, '图书馆 2楼自习区', 4, 1,
   '靠窗一排插座全部断电，手机和电脑都充不了电。',
   '/upload/order/2026/11/16/c1.jpg',
   2, 4, '2026-11-16 10:45:00', NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-16 10:20:00'),

  -- 1 已派单
  (5, 'BN202611170001', '张小雨', '13800000008', 1,
   4, '实验楼 204 实验室', 5, 2,
   '空调不制冷，室温接近 30 度，精密设备散热受影响。',
   NULL,
   1, 6, '2026-11-17 14:30:00', NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-17 14:00:00'),

  -- 0 待派单
  (6, 'BN202611180001', '张小雨', '13800000008', 1,
   1, '1号教学楼 一层大厅', 1, 1,
   '大厅顶灯闪烁，有两盏已经不亮了。',
   NULL,
   0, NULL, NULL, NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-18 08:40:00'),

  -- 0 待派单
  (7, 'BN202611180002', '张小雨', '13800000008', 1,
   2, '2号教学楼 401 办公室', 2, 1,
   '窗户把手松动，关不严，风大的时候一直响。',
   NULL,
   0, NULL, NULL, NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-18 15:10:00'),

  -- 0 待派单，与工单 1 同位置同类型，可用来测「重复报修检测」
  (8, 'BN202611190001', '张小雨', '13800000008', 1,
   1, '1号教学楼 3楼东侧男卫生间', 1, 1,
   '洗手池下水管接口渗水，地面已有积水，希望尽快处理。',
   '/upload/order/2026/11/19/d1.jpg',
   0, NULL, NULL, NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-19 09:12:00'),

  -- 2 维修中
  (9, 'BN202611190002', '张小雨', '13800000008', 1,
   4, '实验楼 器材室', 3, 1,
   '投影幕布升降卡住，遥控器按了没有反应。',
   NULL,
   2, 5, '2026-11-19 11:20:00', NULL, NULL,
   NULL, NULL, 8, 0, '2026-11-19 11:00:00'),

  -- 3 已完成
  (10, 'BN202611190003', '张小雨', '13800000008', 1,
   3, '图书馆 4楼电子阅览室', 4, 1,
   '两台电脑无法上网，网线接口指示灯不亮。',
   NULL,
   3, 4, '2026-11-19 16:40:00', '2026-11-19 17:50:00', NULL,
   NULL, NULL, 8, 0, '2026-11-19 16:20:00');


-- ------------------------------------------------------------
-- 校验
-- ------------------------------------------------------------
SELECT `id`, `order_no`, `reporter_name`, `building_id`, `category`,
       CASE `status` WHEN 0 THEN '待派单' WHEN 1 THEN '已派单' WHEN 2 THEN '维修中'
                     WHEN 3 THEN '已完成' WHEN 4 THEN '已取消' ELSE '已评价' END AS `status_desc`,
       `handler_id`, `create_time`
FROM `repair_order`
WHERE `is_deleted` = 0
ORDER BY `create_time` DESC;
