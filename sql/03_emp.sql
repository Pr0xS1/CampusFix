-- ============================================================
-- 校修通 CampusFix · 03 维修工/管理员/报修人 emp
-- 执行顺序：3 / 7
-- 依赖：dept（emp.dept_id 引用 dept.id，请先执行 01_dept.sql）
-- 说明：唯一参与登录的表。role 决定身份：
--       1 管理员  2 维修工  3 报修人
--       管理员与报修人的 dept_id / job 为 NULL
-- 注意：本脚本会 DROP 重建 emp 表，仅用于初始化
-- ============================================================

CREATE DATABASE IF NOT EXISTS `CampusFix`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `CampusFix`;

DROP TABLE IF EXISTS `emp`;

CREATE TABLE `emp` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT           COMMENT '主键',
  `username`    VARCHAR(20)  NOT NULL                          COMMENT '登录用户名',
  `password`    VARCHAR(64)  NOT NULL                          COMMENT '密码（MD5 32位小写）',
  `name`        VARCHAR(20)  NOT NULL                          COMMENT '真实姓名',
  `gender`      TINYINT      NOT NULL DEFAULT 1                COMMENT '1男 2女',
  `image`       VARCHAR(300)          DEFAULT NULL             COMMENT '头像相对路径',
  `job`         TINYINT               DEFAULT NULL             COMMENT '工种 1电工 2水暖 3木工 4多媒体 5网络 6空调',
  `entrydate`   DATE                  DEFAULT NULL             COMMENT '入职日期',
  `dept_id`     INT UNSIGNED          DEFAULT NULL             COMMENT '所属班组',
  `phone`       VARCHAR(11)           DEFAULT NULL             COMMENT '联系电话',
  `role`        TINYINT      NOT NULL DEFAULT 2                COMMENT '1管理员 2维修工 3报修人',
  `status`      TINYINT      NOT NULL DEFAULT 1                COMMENT '1在职 0停用',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_emp_username` (`username`),
  KEY `idx_emp_dept` (`dept_id`),
  KEY `idx_emp_role` (`role`),
  KEY `idx_emp_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='维修工/管理员/报修人';


-- ------------------------------------------------------------
-- 初始化数据
-- 所有账号初始密码：123456
-- MD5('123456') = e10adc3949ba59abbe56e057f20f883e
-- 与 Java 端 DigestUtils.md5DigestAsHex() 结果一致
-- ------------------------------------------------------------
INSERT INTO `emp`
  (`id`, `username`, `password`, `name`, `gender`, `image`, `job`, `entrydate`, `dept_id`, `phone`, `role`, `status`)
VALUES
  (1, 'admin',    MD5('123456'), '系统管理员', 1, NULL, NULL, '2020-03-01', NULL, '13800000001', 1, 1),
  (2, 'liqiang',  MD5('123456'), '李强',       1, NULL,    2, '2021-06-15',    1, '13800000002', 2, 1),
  (3, 'wangfang', MD5('123456'), '王芳',       2, NULL,    4, '2022-09-01',    3, '13800000003', 2, 1),
  (4, 'zhaolei',  MD5('123456'), '赵磊',       1, NULL,    5, '2020-11-20',    2, '13800000004', 2, 1),
  (5, 'suntao',   MD5('123456'), '孙涛',       1, NULL,    3, '2023-02-10',    4, '13800000005', 2, 1),
  (6, 'zhoumin',  MD5('123456'), '周敏',       2, NULL,    6, '2021-08-05',    5, '13800000006', 2, 1),
  (7, 'chenjie',  MD5('123456'), '陈杰',       1, NULL,    1, '2023-07-01',    1, '13800000007', 2, 1),
  (8, 'stu001',   MD5('123456'), '张小雨',     2, NULL, NULL, '2024-09-01', NULL, '13800000008', 3, 1);


-- ------------------------------------------------------------
-- 校验：带出班组名称与角色中文
-- ------------------------------------------------------------
SELECT e.`id`, e.`username`, e.`name`,
       CASE e.`gender` WHEN 1 THEN '男' ELSE '女' END AS `gender_desc`,
       e.`job`, d.`name` AS `dept_name`, e.`phone`,
       CASE e.`role`   WHEN 1 THEN '管理员' WHEN 2 THEN '维修工' ELSE '报修人' END AS `role_desc`,
       CASE e.`status` WHEN 1 THEN '在职' ELSE '停用' END AS `status_desc`
FROM `emp` e
LEFT JOIN `dept` d ON d.`id` = e.`dept_id`
ORDER BY e.`id`;
