/*
 Navicat Premium Data Transfer - Medical System (Chinese Final Version - 2025 Fixed)
 Date: 2025-11-28
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1. 初始化数据库 (中文版库名)
CREATE DATABASE IF NOT EXISTS `medical_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `medical_system`;

-- 2. 删除旧表
DROP TABLE IF EXISTS `prescription`;
DROP TABLE IF EXISTS `medical_record`;
DROP TABLE IF EXISTS `appointment`;
DROP TABLE IF EXISTS `schedule`;
DROP TABLE IF EXISTS `doctor`;
DROP TABLE IF EXISTS `nurse`;
DROP TABLE IF EXISTS `patient`;
DROP TABLE IF EXISTS `department`;
DROP TABLE IF EXISTS `sys_user`;

-- 3. 创建表结构
CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(100) NOT NULL COMMENT '登录密码',
  `role` varchar(20) NOT NULL COMMENT '角色: ADMIN, DOCTOR, NURSE, PATIENT',
  `status` int DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE `department` (
  `dept_id` int NOT NULL AUTO_INCREMENT,
  `dept_name` varchar(50) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `keywords` varchar(255) DEFAULT NULL COMMENT '智能导诊关键词',
  PRIMARY KEY (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

CREATE TABLE `patient` (
  `patient_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `real_name` varchar(50) NOT NULL,
  `gender` char(1) DEFAULT 'M',
  `age` int DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `id_card` varchar(20) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`patient_id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `fk_patient_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者信息表';

CREATE TABLE `doctor` (
  `doctor_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `dept_id` int NOT NULL,
  `real_name` varchar(50) NOT NULL,
  `title` varchar(50) DEFAULT NULL COMMENT '职称',
  PRIMARY KEY (`doctor_id`),
  KEY `idx_doc_user` (`user_id`),
  KEY `idx_doc_dept` (`dept_id`),
  CONSTRAINT `fk_doc_dept` FOREIGN KEY (`dept_id`) REFERENCES `department` (`dept_id`),
  CONSTRAINT `fk_doc_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生信息表';

CREATE TABLE `nurse` (
  `nurse_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `real_name` varchar(50) NOT NULL,
  `dept_id` int DEFAULT NULL,
  PRIMARY KEY (`nurse_id`),
  KEY `idx_nurse_user` (`user_id`),
  CONSTRAINT `fk_nurse_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护士信息表';

CREATE TABLE `schedule` (
  `schedule_id` bigint NOT NULL AUTO_INCREMENT,
  `doctor_id` bigint NOT NULL,
  `work_date` date NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `max_appointments` int DEFAULT 20,
  `current_appointments` int DEFAULT 0,
  `status` int DEFAULT 1 COMMENT '1正常 0停诊',
  PRIMARY KEY (`schedule_id`),
  KEY `idx_sch_doc` (`doctor_id`),
  CONSTRAINT `fk_sch_doc` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`doctor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

CREATE TABLE `appointment` (
  `apt_id` bigint NOT NULL AUTO_INCREMENT,
  `patient_id` bigint NOT NULL,
  `doctor_id` bigint NOT NULL,
  `schedule_id` bigint NOT NULL,
  `status` int DEFAULT 0 COMMENT '0:已预约 1:已完成 2:已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`apt_id`),
  KEY `idx_apt_pat` (`patient_id`),
  KEY `idx_apt_doc` (`doctor_id`),
  CONSTRAINT `fk_apt_doc` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`doctor_id`),
  CONSTRAINT `fk_apt_pat` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`),
  CONSTRAINT `fk_apt_sch` FOREIGN KEY (`schedule_id`) REFERENCES `schedule` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

CREATE TABLE `medical_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT,
  `apt_id` bigint NOT NULL,
  `patient_id` bigint NOT NULL,
  `doctor_id` bigint NOT NULL,
  `symptom` text COMMENT '症状',
  `diagnosis` text COMMENT '诊断',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_apt` (`apt_id`),
  CONSTRAINT `fk_rec_apt` FOREIGN KEY (`apt_id`) REFERENCES `appointment` (`apt_id`),
  CONSTRAINT `fk_rec_pat` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病历表';

CREATE TABLE `prescription` (
  `pres_id` bigint NOT NULL AUTO_INCREMENT,
  `apt_id` bigint NOT NULL,
  `medication` text NOT NULL COMMENT '药品',
  `usage_instruction` text COMMENT '用法',
  `status` int DEFAULT 0 COMMENT '0:未发药 1:已发药',
  PRIMARY KEY (`pres_id`),
  KEY `idx_pres_apt` (`apt_id`),
  CONSTRAINT `fk_pres_apt` FOREIGN KEY (`apt_id`) REFERENCES `appointment` (`apt_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- 4. 插入初始化数据 (中文)

-- 4.1 科室 (带智能导诊关键词)
INSERT INTO `department` VALUES (1, '内科', '呼吸道、消化道', '感冒,发烧,头痛,咳嗽,腹痛,胃痛,血压,心脏,不舒服,难受');
INSERT INTO `department` VALUES (2, '外科', '外伤、手术', '血,伤口,刀伤,烫伤,脓,手术,包扎,外伤');
INSERT INTO `department` VALUES (3, '骨科', '骨骼、肌肉', '骨折,腿疼,腰疼,关节,扭伤,颈椎,摔伤,骨头');
INSERT INTO `department` VALUES (4, '眼科', '视力、眼疾', '眼,眼睛,视力,近视,模糊,红眼,流泪');
INSERT INTO `department` VALUES (5, '耳鼻喉科', '五官科', '耳鸣,听力,鼻塞,流鼻血,喉咙,嗓子,吞咽');
INSERT INTO `department` VALUES (6, '妇科', '女性健康', '月经,怀孕,痛经,白带,产检,生孩子');

-- 4.2 管理员
INSERT INTO `sys_user` (username, password, role, status) VALUES ('admin', '123456', 'ADMIN', 1);

-- 4.3 医生账号 (使用优化后的命名规范)
INSERT INTO `sys_user` (user_id, username, password, role) VALUES
(101, 'doc_int_1', '123456', 'DOCTOR'), (102, 'doc_int_2', '123456', 'DOCTOR'), (103, 'doc_int_3', '123456', 'DOCTOR'),
(104, 'doc_surg_1', '123456', 'DOCTOR'), (105, 'doc_surg_2', '123456', 'DOCTOR'), (106, 'doc_surg_3', '123456', 'DOCTOR'),
(107, 'doc_orth_1', '123456', 'DOCTOR'), (108, 'doc_orth_2', '123456', 'DOCTOR'), (109, 'doc_orth_3', '123456', 'DOCTOR'),
(110, 'doc_oph_1', '123456', 'DOCTOR'), (111, 'doc_oph_2', '123456', 'DOCTOR'), (112, 'doc_oph_3', '123456', 'DOCTOR'),
(113, 'doc_ent_1', '123456', 'DOCTOR'), (114, 'doc_ent_2', '123456', 'DOCTOR'), (115, 'doc_ent_3', '123456', 'DOCTOR'),
(116, 'doc_gyn_1', '123456', 'DOCTOR'), (117, 'doc_gyn_2', '123456', 'DOCTOR'), (118, 'doc_gyn_3', '123456', 'DOCTOR');

-- 医生详情 (中文名)
INSERT INTO `doctor` (user_id, dept_id, real_name, title) VALUES
(101, 1, '张华', '主任医师'), (102, 1, '李明内', '主治医师'), (103, 1, '王小伟', '医师'),
(104, 2, '刘一刀', '主任医师'), (105, 2, '陈大伟', '副主任医师'), (106, 2, '赵快手', '主治医师'),
(107, 3, '杨铁骨', '主任医师'), (108, 3, '周正骨', '副主任医师'), (109, 3, '吴关节', '医师'),
(110, 4, '孙亮眼', '主任医师'), (111, 4, '郑视力', '主治医师'), (112, 4, '冯清晰', '医师'),
(113, 5, '钱听力', '副主任医师'), (114, 5, '周嗓子', '主治医师'), (115, 5, '陈鼻通', '医师'),
(116, 6, '林温柔', '主任医师'), (117, 6, '苏爱心', '副主任医师'), (118, 6, '高细心', '主治医师');

-- 4.4 护士账号 (使用优化后的命名规范)
INSERT INTO `sys_user` (user_id, username, password, role) VALUES
(201, 'nurse_int_1', '123456', 'NURSE'), (202, 'nurse_int_2', '123456', 'NURSE'),
(203, 'nurse_surg_1', '123456', 'NURSE'), (204, 'nurse_surg_2', '123456', 'NURSE'),
(205, 'nurse_orth_1', '123456', 'NURSE'),
(206, 'nurse_oph_1', '123456', 'NURSE'),
(207, 'nurse_ent_1', '123456', 'NURSE'),
(208, 'nurse_gyn_1', '123456', 'NURSE'), (209, 'nurse_gyn_2', '123456', 'NURSE'), (210, 'nurse_gyn_3', '123456', 'NURSE');

-- 护士详情 (中文名)
INSERT INTO `nurse` (user_id, real_name, dept_id) VALUES
(201, '李护士长', 1), (202, '王小护', 1),
(203, '张小护', 2), (204, '赵小护', 2),
(205, '刘小护', 3),
(206, '陈小护', 4),
(207, '杨小护', 5),
(208, '吴小护', 6), (209, '郑小护', 6), (210, '周小护', 6);

-- 4.5 患者账号
INSERT INTO `sys_user` (user_id, username, password, role) VALUES
(301, 'pat_1', '123456', 'PATIENT'), (302, 'pat_2', '123456', 'PATIENT'), (303, 'pat_3', '123456', 'PATIENT'),
(304, 'pat_4', '123456', 'PATIENT'), (305, 'pat_5', '123456', 'PATIENT'), (306, 'pat_6', '123456', 'PATIENT'),
(307, 'pat_7', '123456', 'PATIENT'), (308, 'pat_8', '123456', 'PATIENT'), (309, 'pat_9', '123456', 'PATIENT'),
(310, 'pat_10', '123456', 'PATIENT'), (311, 'pat_11', '123456', 'PATIENT'), (312, 'pat_12', '123456', 'PATIENT'),
(313, 'pat_13', '123456', 'PATIENT'), (314, 'pat_14', '123456', 'PATIENT'), (315, 'pat_15', '123456', 'PATIENT'),
(316, 'pat_16', '123456', 'PATIENT'), (317, 'pat_17', '123456', 'PATIENT'), (318, 'pat_18', '123456', 'PATIENT'),
(319, 'pat_19', '123456', 'PATIENT'), (320, 'pat_20', '123456', 'PATIENT');

INSERT INTO `patient` (user_id, real_name, gender, age, phone, id_card, address) VALUES
(301, '赵一', 'M', 25, '138001', '110101', '朝阳区'), (302, '钱二', 'F', 30, '138002', '110102', '海淀区'),
(303, '孙三', 'M', 45, '138003', '110103', '浦东新区'), (304, '李四', 'F', 22, '138004', '110104', '天河区'),
(305, '周五', 'M', 55, '138005', '110105', '南山区'), (306, '吴六', 'F', 28, '138006', '110106', '武侯区'),
(307, '郑七', 'M', 60, '138007', '110107', '江汉区'), (308, '王八', 'F', 33, '138008', '110108', '西湖区'),
(309, '冯九', 'M', 18, '138009', '110109', '鼓楼区'), (310, '陈十', 'F', 40, '138010', '110110', '雁塔区'),
(311, '褚十一', 'M', 29, '138011', '110111', '渝中区'), (312, '卫十二', 'F', 24, '138012', '110112', '姑苏区'),
(313, '蒋十三', 'M', 38, '138013', '110113', '和平区'), (314, '沈十四', 'F', 52, '138014', '110114', '岳麓区'),
(315, '韩十五', 'M', 65, '138015', '110115', '和平区'), (316, '杨十六', 'F', 19, '138016', '110116', '市南区'),
(317, '朱十七', 'M', 31, '138017', '110117', '中山区'), (318, '秦十八', 'F', 27, '138018', '110118', '思明区'),
(319, '尤十九', 'M', 44, '138019', '110119', '五华区'), (320, '许二十', 'F', 36, '138020', '110120', '蜀山区');

-- 5. 插入排班数据 (2025年12月28日 - 2025年12月31日)
-- -------------------------------------------------------------

-- 第一天: 2025-12-28 (混合班次)
INSERT INTO `schedule` (doctor_id, work_date, start_time, end_time, max_appointments) VALUES
(1, '2025-12-28', '08:30:00', '11:30:00', 30), -- 张华 (上午)
(4, '2025-12-28', '08:30:00', '11:30:00', 20), -- 刘一刀
(7, '2025-12-28', '08:30:00', '11:30:00', 25), -- 杨铁骨
(10, '2025-12-28', '08:30:00', '11:30:00', 30), -- 孙亮眼
(13, '2025-12-28', '08:30:00', '11:30:00', 20), -- 钱听力
(16, '2025-12-28', '08:30:00', '11:30:00', 20), -- 林温柔
(2, '2025-12-28', '14:00:00', '17:00:00', 20), -- 李明内 (下午)
(5, '2025-12-28', '14:00:00', '17:00:00', 15), -- 陈大伟
(8, '2025-12-28', '14:00:00', '17:00:00', 20), -- 周正骨
(11, '2025-12-28', '14:00:00', '17:00:00', 25), -- 郑视力
(14, '2025-12-28', '14:00:00', '17:00:00', 20), -- 周嗓子
(17, '2025-12-28', '14:00:00', '17:00:00', 20); -- 苏爱心

-- 第二天: 2025-12-29
INSERT INTO `schedule` (doctor_id, work_date, start_time, end_time, max_appointments) VALUES
(3, '2025-12-29', '09:00:00', '12:00:00', 20), -- 王小伟
(6, '2025-12-29', '09:00:00', '12:00:00', 20), -- 赵快手
(9, '2025-12-29', '09:00:00', '12:00:00', 20), -- 吴关节
(12, '2025-12-29', '09:00:00', '12:00:00', 20), -- 冯清晰
(15, '2025-12-29', '09:00:00', '12:00:00', 20), -- 陈鼻通
(18, '2025-12-29', '09:00:00', '12:00:00', 20), -- 高细心
(1, '2025-12-29', '14:00:00', '17:00:00', 30), -- 张华 (下午班)
(4, '2025-12-29', '14:30:00', '17:30:00', 20), -- 刘一刀 (下午班)
(7, '2025-12-29', '14:00:00', '17:00:00', 25); -- 杨铁骨 (下午班)

-- 第三天: 2025-12-30
INSERT INTO `schedule` (doctor_id, work_date, start_time, end_time, max_appointments) VALUES
(2, '2025-12-30', '08:00:00', '12:00:00', 25),
(5, '2025-12-30', '08:30:00', '11:30:00', 20),
(8, '2025-12-30', '08:30:00', '11:30:00', 20),
(10, '2025-12-30', '13:30:00', '16:30:00', 30),
(13, '2025-12-30', '13:30:00', '16:30:00', 20),
(16, '2025-12-30', '13:30:00', '16:30:00', 20);

-- 第四天: 2025-12-31 (跨年班)
INSERT INTO `schedule` (doctor_id, work_date, start_time, end_time, max_appointments) VALUES
(1, '2025-12-31', '08:30:00', '11:30:00', 30),
(3, '2025-12-31', '08:30:00', '11:30:00', 20),
(10, '2025-12-31', '09:00:00', '12:00:00', 30),
(16, '2025-12-31', '09:00:00', '12:00:00', 20);

SET FOREIGN_KEY_CHECKS = 1;