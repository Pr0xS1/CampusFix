-- ============================================================
-- 校修通 CampusFix · 07 操作日志 emp_log
-- 执行顺序：7 / 7
-- 依赖：无（operate_emp_id 逻辑上指向 emp.id）
-- 说明：由 AOP 切面自动写入，业务代码不碰这张表
--       增长最快的表：每个写操作一条，建议按季度归档
--       operate_emp_name 冗余存储，员工被物理删除后日志仍可读
-- 注意：本脚本会 DROP 重建 emp_log 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `emp_log`;

CREATE TABLE `emp_log` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT   COMMENT '主键',
  `operate_emp_id`   INT UNSIGNED          DEFAULT NULL        COMMENT '操作人id',
  `operate_emp_name` VARCHAR(20)           DEFAULT NULL        COMMENT '操作人姓名（冗余）',
  `operate_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `class_name`       VARCHAR(100)          DEFAULT NULL        COMMENT '类名',
  `method_name`      VARCHAR(100)          DEFAULT NULL        COMMENT '方法名',
  `method_params`    VARCHAR(2000)         DEFAULT NULL        COMMENT '入参（截断到 2000 字符）',
  `return_value`     VARCHAR(2000)         DEFAULT NULL        COMMENT '返回值（截断到 2000 字符）',
  `cost_time`        BIGINT                DEFAULT NULL        COMMENT '耗时，毫秒',
  PRIMARY KEY (`id`),
  KEY `idx_log_time` (`operate_time`),
  KEY `idx_log_emp`  (`operate_emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志';


-- ------------------------------------------------------------
-- 初始化数据
-- 实际运行后由 AOP 自动写入，这里只是让日志页面有内容可看
-- ------------------------------------------------------------
INSERT INTO `emp_log`
  (`operate_emp_id`, `operate_emp_name`, `operate_time`, `class_name`, `method_name`,
   `method_params`, `return_value`, `cost_time`)
VALUES
  (1, '系统管理员', '2026-11-13 09:40:12', 'com.campusfix.controller.OrderController', 'assign',
   '[1024, AssignDTO(handlerId=7, remark=水电组陈杰)]', 'Result(code=1)', 42),

  (7, '陈杰',       '2026-11-13 09:48:31', 'com.campusfix.controller.OrderController', 'accept',
   '[1024]', 'Result(code=1)', 18),

  (7, '陈杰',       '2026-11-13 11:20:07', 'com.campusfix.controller.OrderController', 'finish',
   '[1024, FinishDTO(content=更换密封圈并做防水处理, finishImages=[1 张])]', 'Result(code=1)', 96),

  (8, '张小雨',     '2026-11-13 11:35:22', 'com.campusfix.controller.OrderController', 'appraise',
   '[1024, AppraiseDTO(score=5, remark=处理很快)]', 'Result(code=1)', 25),

  (1, '系统管理员', '2026-11-14 08:20:44', 'com.campusfix.controller.OrderController', 'assign',
   '[1025, AssignDTO(handlerId=3, remark=多媒体组王芳)]', 'Result(code=1)', 39),

  (3, '王芳',       '2026-11-14 10:05:18', 'com.campusfix.controller.OrderController', 'finish',
   '[1025, FinishDTO(content=更换 HDMI 线并重新调试, finishImages=[2 张])]', 'Result(code=1)', 132),

  (8, '张小雨',     '2026-11-15 19:52:03', 'com.campusfix.controller.OrderController', 'cancel',
   '[1026, CancelDTO(reason=个人物品卡住滑轨)]', 'Result(code=1)', 21),

  (1, '系统管理员', '2026-11-19 11:20:56', 'com.campusfix.controller.OrderController', 'assign',
   '[1030, AssignDTO(handlerId=5, remark=门窗木工组孙涛)]', 'Result(code=1)', 37),

  (1, '系统管理员', '2026-11-19 16:42:10', 'com.campusfix.controller.DeptController', 'save',
   '[DeptDTO(name=保洁组, sort=6)]', 'Result(code=1)', 28),

  (1, '系统管理员', '2026-11-19 16:45:33', 'com.campusfix.controller.BuildingController', 'delete',
   '[6]', 'Result(code=0, msg=该楼宇下还有报修记录，不能删除)', 15);


-- ------------------------------------------------------------
-- 校验：按操作人汇总
-- ------------------------------------------------------------
SELECT `operate_emp_name`, COUNT(*) AS `op_count`,
       ROUND(AVG(`cost_time`), 1) AS `avg_cost_ms`,
       MAX(`operate_time`) AS `last_time`
FROM `emp_log`
GROUP BY `operate_emp_id`, `operate_emp_name`
ORDER BY `op_count` DESC;
