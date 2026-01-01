/*
 Navicat Premium Dump SQL

 Source Server         : jw
 Source Server Type    : MySQL
 Source Server Version : 80043 (8.0.43)
 Source Host           : localhost:3306
 Source Schema         : edu_admin

 Target Server Type    : MySQL
 Target Server Version : 80043 (8.0.43)
 File Encoding         : 65001

 Date: 02/01/2026 04:06:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for class_info
-- ----------------------------
DROP TABLE IF EXISTS `class_info`;
CREATE TABLE `class_info`  (
  `class_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级编号',
  `class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级名称',
  `major_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属专业',
  `grade` int NOT NULL COMMENT '年级(入学年份)',
  `student_count` int NULL DEFAULT 0 COMMENT '学生人数',
  `counselor` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '辅导员',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`class_id`) USING BTREE,
  INDEX `idx_major`(`major_id` ASC) USING BTREE,
  INDEX `idx_grade`(`grade` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '班级表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of class_info
-- ----------------------------
INSERT INTO `class_info` VALUES ('20210101', '2021级软件工程1班', '0101', 2021, 41, '刘老师', '2025-12-29 04:53:09');
INSERT INTO `class_info` VALUES ('20220101', '2022级软件工程1班', '0101', 2022, 42, '王老师', '2025-12-29 04:53:09');
INSERT INTO `class_info` VALUES ('20220102', '2022级软件工程2班', '0101', 2022, 44, '王老师', '2025-12-29 04:53:09');
INSERT INTO `class_info` VALUES ('20230101', '2023级软件工程1班', '0101', 2023, 45, '张老师', '2025-12-29 04:53:09');
INSERT INTO `class_info` VALUES ('20230102', '2023级软件工程2班', '0101', 2023, 43, '张老师', '2025-12-29 04:53:09');
INSERT INTO `class_info` VALUES ('20230103', '2023级计算机1班', '0102', 2023, 40, '李老师', '2025-12-29 04:53:09');

-- ----------------------------
-- Table structure for class_unit
-- ----------------------------
DROP TABLE IF EXISTS `class_unit`;
CREATE TABLE `class_unit`  (
  `unit_id` bigint NOT NULL AUTO_INCREMENT COMMENT '教学班ID',
  `course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID',
  `teacher_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '授课教师',
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期',
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教学班名称(如:高等数学-01班)',
  `capacity` int NOT NULL DEFAULT 60 COMMENT '容量上限',
  `selected_count` int NULL DEFAULT 0 COMMENT '已选人数',
  `target_grade` int NULL DEFAULT NULL COMMENT '面向年级',
  `target_major` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '面向专业(多个用逗号分隔)',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:1正常选课 2已结课 0停开',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `class_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联行政班级ID',
  PRIMARY KEY (`unit_id`) USING BTREE,
  INDEX `idx_course`(`course_id` ASC) USING BTREE,
  INDEX `idx_teacher`(`teacher_id` ASC) USING BTREE,
  INDEX `idx_semester`(`semester_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 107 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教学班表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of class_unit
-- ----------------------------
INSERT INTO `class_unit` VALUES (1, 'C001', 'T001', '2025-2026-2', '2023级软件工程1班', 120, 0, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230101');
INSERT INTO `class_unit` VALUES (2, 'C001', 'T005', '2025-2026-2', '2023级软件工程2班', 120, 1, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230102');
INSERT INTO `class_unit` VALUES (3, 'C003', 'T004', '2025-2026-2', '2023级软件工程1班', 60, 2, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230101');
INSERT INTO `class_unit` VALUES (4, 'C003', 'T004', '2025-2026-2', '2023级软件工程2班', 60, 2, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230102');
INSERT INTO `class_unit` VALUES (5, 'C007', 'T001', '2025-2026-2', '2023级软件工程1班', 60, 3, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230101');
INSERT INTO `class_unit` VALUES (6, 'C007', 'T003', '2025-2026-2', '2023级软件工程2班', 60, 1, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230102');
INSERT INTO `class_unit` VALUES (7, 'C017', 'T002', '2025-2026-2', '2023级软件工程1班', 120, 1, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230101');
INSERT INTO `class_unit` VALUES (8, 'C018', 'T003', '2025-2026-2', '2023级软件工程1班', 40, 0, 2024, NULL, 1, NULL, '2025-12-29 04:53:10', '20230101');
INSERT INTO `class_unit` VALUES (9, 'C008', 'T001', '2025-2026-2', '2022级软件工程1班', 60, 3, 2023, NULL, 1, NULL, '2025-12-29 04:53:10', '20220101');
INSERT INTO `class_unit` VALUES (10, 'C009', 'T005', '2025-2026-2', '2022级软件工程2班', 60, 3, 2023, NULL, 1, NULL, '2025-12-29 04:53:10', '20220102');
INSERT INTO `class_unit` VALUES (11, 'C010', 'T002', '2025-2026-2', '2022级软件工程1班', 60, 3, 2023, NULL, 1, NULL, '2025-12-29 04:53:10', '20220101');
INSERT INTO `class_unit` VALUES (12, 'C014', 'T003', '2025-2026-2', '2022级软件工程2班', 50, 1, 2023, NULL, 1, NULL, '2025-12-29 04:53:10', '20220102');
INSERT INTO `class_unit` VALUES (13, 'C015', 'T001', '2025-2026-2', '2022级软件工程1班', 50, 0, NULL, NULL, 1, NULL, '2025-12-29 04:53:10', '20220101');
INSERT INTO `class_unit` VALUES (14, 'C011', 'T003', '2025-2026-2', '2021级软件工程1班', 60, 0, 2022, NULL, 1, NULL, '2025-12-29 04:53:10', '20210101');
INSERT INTO `class_unit` VALUES (15, 'C012', 'T005', '2025-2026-2', '2021级软件工程1班', 60, 0, 2022, NULL, 1, NULL, '2025-12-29 04:53:10', '20210101');
INSERT INTO `class_unit` VALUES (16, 'C013', 'T001', '2025-2026-2', '2021级软件工程1班', 60, 0, 2022, NULL, 1, NULL, '2025-12-29 04:53:10', '20210101');
INSERT INTO `class_unit` VALUES (17, 'C011', 'T003', '2023-2024-1', '计算机组成原理-01班', 50, 3, NULL, NULL, 1, NULL, '2026-01-01 20:28:45', NULL);
INSERT INTO `class_unit` VALUES (18, 'C016', 'T004', '2023-2024-1', '操作系统核心-01班', 50, 2, NULL, NULL, 1, NULL, '2026-01-01 20:28:45', NULL);
INSERT INTO `class_unit` VALUES (19, 'C020', 'T005', '2023-2024-1', '算法导论-01班', 50, 1, NULL, NULL, 1, NULL, '2026-01-01 20:28:45', NULL);
INSERT INTO `class_unit` VALUES (20, 'C011', 'T003', '2023-2024-1', '璁＄畻鏈虹粍鎴愬師鐞?01鐝', 50, 0, NULL, NULL, 1, NULL, '2026-01-01 20:31:49', NULL);
INSERT INTO `class_unit` VALUES (21, 'C016', 'T004', '2023-2024-1', '鎿嶄綔绯荤粺鏍稿績-01鐝', 50, 0, NULL, NULL, 1, NULL, '2026-01-01 20:31:49', NULL);
INSERT INTO `class_unit` VALUES (22, 'C020', 'T005', '2023-2024-1', '绠楁硶瀵艰?-01鐝', 50, 0, NULL, NULL, 1, NULL, '2026-01-01 20:31:49', NULL);
INSERT INTO `class_unit` VALUES (101, 'COURSE001', 'T001', '2024-1', 'HigherMath01', 60, 45, NULL, NULL, 0, NULL, '2026-01-02 00:04:45', NULL);
INSERT INTO `class_unit` VALUES (102, 'COURSE002', 'T001', '2024-1', 'CollegeEnglish01', 50, 38, NULL, NULL, 0, NULL, '2026-01-02 00:04:45', NULL);
INSERT INTO `class_unit` VALUES (103, 'COURSE003', 'T001', '2024-1', 'Programming01', 40, 35, NULL, NULL, 0, NULL, '2026-01-02 00:04:45', NULL);
INSERT INTO `class_unit` VALUES (104, 'COURSE004', 'T001', '2024-1', 'Management01', 45, 28, NULL, NULL, 0, NULL, '2026-01-02 00:04:45', NULL);
INSERT INTO `class_unit` VALUES (105, 'COURSE005', 'T001', '2024-1', 'MechDrawing01', 35, 22, NULL, NULL, 0, NULL, '2026-01-02 00:04:45', NULL);
INSERT INTO `class_unit` VALUES (106, 'C001', 'T002', '2025-2026-2', '高等数学A(上)-2023级软件工程1班', 60, 1, NULL, NULL, 1, NULL, '2026-01-02 01:35:35', '20230101');

-- ----------------------------
-- Table structure for classroom
-- ----------------------------
DROP TABLE IF EXISTS `classroom`;
CREATE TABLE `classroom`  (
  `room_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教室编号',
  `room_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教室名称',
  `building` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所在楼宇',
  `floor` int NULL DEFAULT NULL COMMENT '楼层',
  `capacity` int NOT NULL COMMENT '容量',
  `room_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '普通教室' COMMENT '类型:普通教室/多媒体教室/机房/实验室',
  `has_ac` tinyint NULL DEFAULT 0 COMMENT '是否有空调',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:1可用 0不可用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `has_multimedia` tinyint(1) NULL DEFAULT 0 COMMENT '是否有多媒体(0:无, 1:有)',
  PRIMARY KEY (`room_id`) USING BTREE,
  INDEX `idx_building`(`building` ASC) USING BTREE,
  INDEX `idx_type`(`room_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教室表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of classroom
-- ----------------------------
INSERT INTO `classroom` VALUES ('A101', 'A楼101', 'A教学楼', 1, 120, '多媒体教室', 0, 0, '2025-12-29 04:53:09', 1);
INSERT INTO `classroom` VALUES ('A102', 'A楼102', 'A教学楼', 1, 120, '多媒体教室', 1, 0, '2025-12-29 04:53:09', 1);
INSERT INTO `classroom` VALUES ('A201', 'A楼201', 'A教学楼', 2, 80, '多媒体教室', 1, 0, '2025-12-29 04:53:09', 1);
INSERT INTO `classroom` VALUES ('A202', 'A楼202', 'A教学楼', 2, 80, '普通教室', 0, 1, '2025-12-29 04:53:09', 0);
INSERT INTO `classroom` VALUES ('B101', 'B楼101', 'B教学楼', 1, 60, '多媒体教室', 1, 1, '2025-12-29 04:53:09', 1);
INSERT INTO `classroom` VALUES ('B102', 'B楼102', 'B教学楼', 1, 60, '普通教室', 1, 1, '2025-12-29 04:53:09', 0);
INSERT INTO `classroom` VALUES ('C301', '机房301', 'C实验楼', 3, 50, '机房', 1, 1, '2025-12-29 04:53:09', 0);
INSERT INTO `classroom` VALUES ('C302', '机房302', 'C实验楼', 3, 50, '机房', 1, 1, '2025-12-29 04:53:09', 0);
INSERT INTO `classroom` VALUES ('D101', '实验室101', 'D实验楼', 1, 30, '实验室', 1, 1, '2025-12-29 04:53:09', 0);

-- ----------------------------
-- Table structure for college
-- ----------------------------
DROP TABLE IF EXISTS `college`;
CREATE TABLE `college`  (
  `college_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学院编号',
  `college_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学院名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学院简介',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`college_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学院表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of college
-- ----------------------------
INSERT INTO `college` VALUES ('01', '信息工程学院', '培养信息技术领域高级人才', '2025-12-29 04:53:09');
INSERT INTO `college` VALUES ('02', '经济管理学院', '培养经济管理领域高级人才', '2025-12-29 04:53:09');
INSERT INTO `college` VALUES ('03', '地球科学学院', '培养地球科学领域高级人才', '2025-12-29 04:53:09');
INSERT INTO `college` VALUES ('04', '土木工程学院', '培养土木工程领域高级人才', '2025-12-29 04:53:09');
INSERT INTO `college` VALUES ('05', '外国语学院', '培养外语专业高级人才', '2025-12-29 04:53:09');
INSERT INTO `college` VALUES ('06', '06', '', '2025-12-29 13:26:19');

-- ----------------------------
-- Table structure for course
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`  (
  `course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程编号',
  `course_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程名称',
  `credit` decimal(3, 1) NOT NULL COMMENT '学分',
  `hours` int NOT NULL COMMENT '总学时',
  `theory_hours` int NULL DEFAULT 0 COMMENT '理论学时',
  `practice_hours` int NULL DEFAULT 0 COMMENT '实践学时',
  `course_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型:公共必修/专业必修/专业选修/通识选修',
  `exam_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '考试' COMMENT '考核方式:考试/考查',
  `college_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开课学院',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '课程简介',
  `pre_course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '先修课程',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`course_id`) USING BTREE,
  INDEX `idx_type`(`course_type` ASC) USING BTREE,
  INDEX `idx_college`(`college_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course
-- ----------------------------
INSERT INTO `course` VALUES ('C001', '高等数学A(上)', 5.0, 80, 80, 0, '公共必修', '考试', '01', '主要内容包括函数、极限、导数、积分等', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C002', '高等数学A(下)', 5.0, 80, 80, 0, '公共必修', '考试', '01', '主要内容包括多元函数、级数、微分方程等', 'C001', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C003', '大学英语(一)', 3.0, 48, 48, 0, '公共必修', '考试', '05', '大学英语基础课程', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C004', '大学英语(二)', 3.0, 48, 48, 0, '公共必修', '考试', '05', '大学英语进阶课程', 'C003', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C005', '线性代数', 3.0, 48, 48, 0, '公共必修', '考试', '01', '矩阵、行列式、线性方程组等', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C006', '概率论与数理统计', 3.0, 48, 48, 0, '公共必修', '考试', '01', '概率、随机变量、统计推断等', 'C001', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C007', '程序设计基础(C语言)', 4.0, 64, 48, 16, '专业必修', '考试', '01', 'C语言程序设计入门', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C008', '面向对象程序设计(Java)', 4.0, 64, 48, 16, '专业必修', '考试', '01', 'Java语言与面向对象编程', 'C007', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C009', '数据结构', 4.0, 64, 48, 16, '专业必修', '考试', '01', '线性表、树、图、排序、查找等', 'C007', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C010', '数据库原理', 3.5, 56, 40, 16, '专业必修', '考试', '01', '关系数据库理论与SQL', 'C007', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C011', '计算机网络', 3.5, 56, 48, 8, '专业必修', '考试', '01', '网络体系结构、TCP/IP协议等', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C012', '操作系统', 3.5, 56, 48, 8, '专业必修', '考试', '01', '进程管理、内存管理、文件系统等', 'C007', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C013', '软件工程', 3.0, 48, 40, 8, '专业必修', '考试', '01', '软件开发过程、方法与工具', 'C008', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C014', 'Web前端开发', 3.0, 48, 32, 16, '专业选修', '考查', '01', 'HTML、CSS、JavaScript等', 'C007', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C015', 'Python程序设计', 2.0, 32, 24, 8, '专业选修', '考查', '01', 'Python语言基础与应用', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C016', '大学物理', 4.0, 64, 56, 8, '公共必修', '考试', '03', '力学、热学、电磁学、光学等', 'C001', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C017', '思想道德与法治', 3.0, 48, 48, 0, '公共必修', '考查', NULL, '思想政治理论课程', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C018', '体育(一)', 1.0, 32, 0, 32, '公共必修', '考查', NULL, '大学体育课程', NULL, '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C019', '人工智能导论', 2.0, 32, 24, 8, '专业选修', '考查', '01', '人工智能基础知识介绍', 'C009', '2025-12-29 04:53:09');
INSERT INTO `course` VALUES ('C020', '移动应用开发', 3.0, 48, 32, 16, '专业选修', '考查', '01', 'Android/iOS应用开发', 'C008', '2025-12-29 04:53:09');

-- ----------------------------
-- Table structure for course_schedule
-- ----------------------------
DROP TABLE IF EXISTS `course_schedule`;
CREATE TABLE `course_schedule`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '课表ID',
  `unit_id` bigint NOT NULL COMMENT '关联教学班ID',
  `day_of_week` int NOT NULL COMMENT '星期几(1-7)',
  `start_section` int NOT NULL COMMENT '开始节次(1-12)',
  `end_section` int NOT NULL COMMENT '结束节次(1-12)',
  `room_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室ID',
  `week_start` int NULL DEFAULT 1 COMMENT '起始周',
  `week_end` int NULL DEFAULT 18 COMMENT '结束周',
  `week_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'ALL' COMMENT '周类型(ALL/ODD/EVEN 全部/单周/双周)',
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_unit`(`unit_id` ASC) USING BTREE,
  INDEX `idx_semester`(`semester_id` ASC) USING BTREE,
  INDEX `idx_room`(`room_id` ASC) USING BTREE,
  INDEX `idx_time`(`day_of_week` ASC, `start_section` ASC, `end_section` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 194 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程表/时间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_schedule
-- ----------------------------
INSERT INTO `course_schedule` VALUES (169, 1, 1, 1, 2, 'A101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (170, 1, 3, 1, 2, 'A101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (171, 2, 1, 3, 4, 'A102', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (172, 2, 3, 3, 4, 'A102', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (173, 3, 2, 1, 2, 'B101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (174, 4, 2, 3, 4, 'B101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (175, 5, 1, 5, 6, 'C301', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (176, 5, 4, 1, 2, 'C301', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (177, 6, 1, 7, 8, 'C302', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (178, 6, 4, 3, 4, 'C302', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (179, 7, 5, 1, 2, 'A101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (180, 8, 3, 5, 6, 'D101', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (181, 9, 2, 5, 6, 'C301', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (182, 9, 5, 3, 4, 'C301', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (183, 10, 3, 7, 8, 'A201', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (184, 10, 5, 5, 6, 'A201', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (185, 11, 2, 7, 8, 'A201', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (186, 12, 4, 5, 6, 'C302', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (187, 13, 4, 7, 8, 'C301', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (188, 14, 1, 1, 2, 'A202', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (189, 14, 3, 3, 4, 'A202', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (190, 15, 2, 1, 2, 'A201', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (191, 15, 4, 1, 2, 'A201', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (192, 16, 5, 5, 6, 'A202', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:34:40', '2026-01-02 01:34:40');
INSERT INTO `course_schedule` VALUES (193, 106, 6, 1, 2, 'A202', 1, 18, 'ALL', '2025-2026-2', '2026-01-02 01:35:35', '2026-01-02 01:35:35');

-- ----------------------------
-- Table structure for course_selection
-- ----------------------------
DROP TABLE IF EXISTS `course_selection`;
CREATE TABLE `course_selection`  (
  `selection_id` bigint NOT NULL AUTO_INCREMENT COMMENT '选课ID',
  `stu_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学生学号',
  `unit_id` bigint NOT NULL COMMENT '教学班ID',
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期',
  `selection_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:1已选 2已退 3待筛选',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`selection_id`) USING BTREE,
  UNIQUE INDEX `uk_stu_unit`(`stu_id` ASC, `unit_id` ASC) USING BTREE,
  INDEX `idx_stu`(`stu_id` ASC) USING BTREE,
  INDEX `idx_unit`(`unit_id` ASC) USING BTREE,
  INDEX `idx_semester`(`semester_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '选课表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_selection
-- ----------------------------
INSERT INTO `course_selection` VALUES (1, '2023010101', 1, '2025-2026-2', '2025-12-29 04:53:10', 2, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (2, '2023010101', 3, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (3, '2023010101', 5, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (4, '2023010102', 1, '2025-2026-2', '2025-12-29 04:53:10', 2, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (5, '2023010102', 3, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (6, '2023010102', 6, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (7, '2023010103', 2, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (8, '2023010103', 4, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (9, '2023010103', 5, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (10, '2022010101', 9, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (11, '2022010101', 10, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (12, '2022010101', 11, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (13, '2022010101', 12, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (14, '2022010102', 9, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (15, '2022010102', 10, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (16, '2022010102', 11, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (17, '2022010103', 9, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (18, '2022010103', 10, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (19, '2022010103', 11, '2025-2026-2', '2025-12-29 04:53:10', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (20, '2022010101', 1, '2023-2024-1', '2023-09-01 10:00:00', 2, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (21, '2022010102', 1, '2023-2024-1', '2023-09-01 10:00:00', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (22, '2022010103', 1, '2023-2024-1', '2023-09-01 10:00:00', 1, '2025-12-29 04:53:10');
INSERT INTO `course_selection` VALUES (23, '2022010101', 2, '2025-2026-2', '2025-12-29 13:12:34', 2, '2025-12-29 13:12:34');
INSERT INTO `course_selection` VALUES (24, '2022010101', 3, '2025-2026-2', '2025-12-29 13:12:46', 2, '2025-12-29 13:12:46');
INSERT INTO `course_selection` VALUES (28, '2022010101', 4, '2025-2026-2', '2025-12-29 13:24:48', 1, '2025-12-29 13:24:48');
INSERT INTO `course_selection` VALUES (30, '2022010101', 5, '2025-2026-2', '2025-12-29 13:25:01', 1, '2025-12-29 13:25:01');
INSERT INTO `course_selection` VALUES (33, '2023010101', 17, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (34, '2023010102', 17, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (35, '2023010103', 17, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (36, '2023010101', 18, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (37, '2023010102', 18, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (38, '2023010101', 19, '2023-2024-1', '2026-01-01 20:28:45', 1, '2026-01-01 20:28:45');
INSERT INTO `course_selection` VALUES (45, '2023010101', 106, '2025-2026-2', '2026-01-02 01:36:14', 1, '2026-01-02 01:36:13');
INSERT INTO `course_selection` VALUES (46, '2023010101', 7, '2025-2026-2', '2026-01-02 02:50:42', 1, '2026-01-02 02:50:41');

-- ----------------------------
-- Table structure for exam_invigilator
-- ----------------------------
DROP TABLE IF EXISTS `exam_invigilator`;
CREATE TABLE `exam_invigilator`  (
  `invigilator_id` bigint NOT NULL AUTO_INCREMENT COMMENT '监考ID',
  `arrangement_id` bigint NOT NULL COMMENT '所属考场安排ID',
  `teacher_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教师工号',
  `is_chief` tinyint NULL DEFAULT 0 COMMENT '是否为主考/巡考',
  PRIMARY KEY (`invigilator_id`) USING BTREE,
  UNIQUE INDEX `uk_teacher_time`(`teacher_id` ASC, `arrangement_id` ASC) USING BTREE COMMENT '防止教师时间冲突',
  INDEX `idx_arrangement`(`arrangement_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '监考人员分配表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_invigilator
-- ----------------------------
INSERT INTO `exam_invigilator` VALUES (6, 2, 'T001', 0);
INSERT INTO `exam_invigilator` VALUES (7, 2, 'T002', 0);
INSERT INTO `exam_invigilator` VALUES (8, 3, 'T001', 0);
INSERT INTO `exam_invigilator` VALUES (9, 3, 'T002', 0);
INSERT INTO `exam_invigilator` VALUES (10, 4, 'T001', 0);
INSERT INTO `exam_invigilator` VALUES (11, 4, 'T002', 0);

-- ----------------------------
-- Table structure for exam_plan
-- ----------------------------
DROP TABLE IF EXISTS `exam_plan`;
CREATE TABLE `exam_plan`  (
  `plan_id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `plan_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '考试计划名称',
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '对应学期',
  `start_date` date NOT NULL COMMENT '全国/全校开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 1-草稿, 2-已发布, 3-考试中, 4-已结束',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`plan_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考试计划表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_plan
-- ----------------------------
INSERT INTO `exam_plan` VALUES (1, '1', '2025-2026-2', '2026-01-01', '2026-01-31', 1, '', '2026-01-02 02:03:33', '2026-01-02 02:03:33');

-- ----------------------------
-- Table structure for exam_room_arrangement
-- ----------------------------
DROP TABLE IF EXISTS `exam_room_arrangement`;
CREATE TABLE `exam_room_arrangement`  (
  `arrangement_id` bigint NOT NULL AUTO_INCREMENT COMMENT '编排ID',
  `task_id` bigint NOT NULL COMMENT '所属任务ID',
  `room_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教室ID',
  `target_class_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '目标行政班ID(可选)',
  `target_class_id2` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '目标行政班ID2',
  `exam_date` date NOT NULL COMMENT '考试日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `capacity` int NOT NULL COMMENT '本考场容纳考生数',
  `current_count` int NULL DEFAULT 0 COMMENT '已分配考生数',
  PRIMARY KEY (`arrangement_id`) USING BTREE,
  INDEX `idx_task`(`task_id` ASC) USING BTREE,
  INDEX `idx_room`(`room_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考场安排表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_room_arrangement
-- ----------------------------
INSERT INTO `exam_room_arrangement` VALUES (3, 1, 'A101', '', '', '2026-01-03', '02:22:24', '03:22:23', 30, 4);
INSERT INTO `exam_room_arrangement` VALUES (4, 4, 'A102', '', '', '2026-01-01', '02:33:48', '03:33:48', 30, 1);

-- ----------------------------
-- Table structure for exam_student
-- ----------------------------
DROP TABLE IF EXISTS `exam_student`;
CREATE TABLE `exam_student`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `arrangement_id` bigint NOT NULL COMMENT '所属考场安排ID',
  `stu_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学号',
  `seat_number` int NULL DEFAULT NULL COMMENT '座位号',
  `ticket_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '准考证号',
  `status` tinyint NULL DEFAULT 1 COMMENT '考试状态: 1-正常, 2-缺考, 3-违纪, 4-缓考',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '违纪事项说明或其他备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_stu_task`(`stu_id` ASC, `arrangement_id` ASC) USING BTREE COMMENT '防止学生重复排位',
  INDEX `idx_arrangement`(`arrangement_id` ASC) USING BTREE,
  INDEX `idx_stu`(`stu_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考生座位详情表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_student
-- ----------------------------
INSERT INTO `exam_student` VALUES (5, 1, '2023010103', 1, 'T1-2023010103', 1, NULL);
INSERT INTO `exam_student` VALUES (6, 1, '2023010101', 2, 'T1-2023010101', 1, NULL);
INSERT INTO `exam_student` VALUES (7, 1, '2022010102', 3, 'T1-2022010102', 1, NULL);
INSERT INTO `exam_student` VALUES (8, 1, '2022010103', 4, 'T1-2022010103', 1, NULL);
INSERT INTO `exam_student` VALUES (9, 2, '2023010103', 1, 'T1-2023010103', 1, NULL);
INSERT INTO `exam_student` VALUES (10, 2, '2023010101', 2, 'T1-2023010101', 1, NULL);
INSERT INTO `exam_student` VALUES (11, 2, '2022010102', 3, 'T1-2022010102', 1, NULL);
INSERT INTO `exam_student` VALUES (12, 2, '2022010103', 4, 'T1-2022010103', 1, NULL);
INSERT INTO `exam_student` VALUES (13, 3, '2023010103', 1, 'T1-2023010103', 1, NULL);
INSERT INTO `exam_student` VALUES (14, 3, '2023010101', 2, 'T1-2023010101', 1, NULL);
INSERT INTO `exam_student` VALUES (15, 3, '2022010102', 3, 'T1-2022010102', 1, NULL);
INSERT INTO `exam_student` VALUES (16, 3, '2022010103', 4, 'T1-2022010103', 1, NULL);
INSERT INTO `exam_student` VALUES (18, 4, '2023010101', 1, 'T1-2023010101', 1, NULL);

-- ----------------------------
-- Table structure for exam_task
-- ----------------------------
DROP TABLE IF EXISTS `exam_task`;
CREATE TABLE `exam_task`  (
  `task_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `plan_id` bigint NOT NULL COMMENT '所属计划ID',
  `course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID',
  `exam_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '闭卷' COMMENT '考试形式: 闭卷/开卷/上机/面试',
  `duration` int NOT NULL DEFAULT 120 COMMENT '考试时长(分钟)',
  `total_score` decimal(5, 1) NULL DEFAULT 100.0 COMMENT '总分',
  `pass_score` decimal(5, 1) NULL DEFAULT 60.0 COMMENT '及格分',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 1-待安排, 2-已安排',
  PRIMARY KEY (`task_id`) USING BTREE,
  INDEX `idx_plan`(`plan_id` ASC) USING BTREE,
  INDEX `idx_course`(`course_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考试科目任务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_task
-- ----------------------------
INSERT INTO `exam_task` VALUES (1, 1, 'C001', '闭卷', 120, 100.0, 60.0, 2);
INSERT INTO `exam_task` VALUES (2, 1, 'C003', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (3, 1, 'C007', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (4, 1, 'C017', '闭卷', 120, 100.0, 60.0, 2);
INSERT INTO `exam_task` VALUES (5, 1, 'C018', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (6, 1, 'C008', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (7, 1, 'C009', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (8, 1, 'C010', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (9, 1, 'C014', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (10, 1, 'C015', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (11, 1, 'C011', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (12, 1, 'C012', '闭卷', 120, 100.0, 60.0, 1);
INSERT INTO `exam_task` VALUES (13, 1, 'C013', '闭卷', 120, 100.0, 60.0, 1);

-- ----------------------------
-- Table structure for leave_request
-- ----------------------------
DROP TABLE IF EXISTS `leave_request`;
CREATE TABLE `leave_request`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `applicant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人ID（学号/工号）',
  `applicant_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人姓名',
  `applicant_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人类型(STUDENT/TEACHER)',
  `leave_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请假类型（事假/病假/其他）',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `days` int NOT NULL COMMENT '请假天数',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请假原因',
  `status` int NULL DEFAULT 0 COMMENT '状态(0待审核 1已批准 2已拒绝)',
  `reviewer_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核人ID',
  `review_comment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核意见',
  `review_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_applicant`(`applicant_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '请假申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of leave_request
-- ----------------------------
INSERT INTO `leave_request` VALUES (1, 'T001', '王建国', 'TEACHER', '病假', '2026-01-02', '2026-02-01', 31, '1', 1, 'admin', '', '2026-01-02 00:31:56', '2026-01-02 00:31:41', '2026-01-02 00:31:56');

-- ----------------------------
-- Table structure for major
-- ----------------------------
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major`  (
  `major_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '专业编号',
  `major_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '专业名称',
  `college_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属学院',
  `education_year` int NULL DEFAULT 4 COMMENT '学制(年)',
  `degree` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '工学' COMMENT '学位类型',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`major_id`) USING BTREE,
  INDEX `idx_college`(`college_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '专业表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of major
-- ----------------------------
INSERT INTO `major` VALUES ('0101', '软件工程', '01', 4, '工学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0102', '计算机科学与技术', '01', 4, '工学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0103', '数据科学与大数据技术', '01', 4, '工学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0104', '网络工程', '01', 4, '工学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0201', '工商管理', '02', 4, '管理学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0202', '会计学', '02', 4, '管理学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0301', '地质学', '03', 4, '理学', '2025-12-29 04:53:09');
INSERT INTO `major` VALUES ('0401', '土木工程', '04', 4, '工学', '2025-12-29 04:53:09');

-- ----------------------------
-- Table structure for schedule
-- ----------------------------
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule`  (
  `schedule_id` bigint NOT NULL AUTO_INCREMENT COMMENT '课表ID',
  `unit_id` bigint NOT NULL COMMENT '教学班ID',
  `room_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教室ID',
  `weekday` tinyint NOT NULL COMMENT '星期几:1-7',
  `start_section` tinyint NOT NULL COMMENT '开始节次:1-12',
  `end_section` tinyint NOT NULL COMMENT '结束节次:1-12',
  `start_week` tinyint NULL DEFAULT 1 COMMENT '开始周次',
  `end_week` tinyint NULL DEFAULT 16 COMMENT '结束周次',
  `week_type` tinyint NULL DEFAULT 0 COMMENT '单双周:0每周 1单周 2双周',
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`schedule_id`) USING BTREE,
  INDEX `idx_unit`(`unit_id` ASC) USING BTREE,
  INDEX `idx_room`(`room_id` ASC) USING BTREE,
  INDEX `idx_time`(`weekday` ASC, `start_section` ASC) USING BTREE,
  INDEX `idx_semester`(`semester_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课表表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of schedule
-- ----------------------------
INSERT INTO `schedule` VALUES (1, 1, 'A101', 1, 1, 2, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (2, 1, 'A101', 3, 1, 2, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (3, 2, 'A102', 1, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (4, 2, 'A102', 3, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (5, 3, 'B101', 2, 1, 2, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (6, 4, 'B101', 2, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (7, 5, 'C301', 1, 5, 6, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (8, 5, 'C301', 4, 1, 2, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (9, 6, 'C302', 1, 7, 8, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (10, 6, 'C302', 4, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (11, 9, 'C301', 2, 5, 6, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (12, 9, 'C301', 5, 1, 2, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (13, 10, 'A201', 3, 5, 6, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (14, 10, 'A201', 5, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (15, 11, 'C301', 3, 7, 8, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (16, 12, 'C302', 4, 5, 6, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (17, 14, 'A202', 2, 7, 8, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (18, 15, 'A201', 1, 3, 4, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');
INSERT INTO `schedule` VALUES (19, 16, 'A202', 5, 5, 6, 1, 16, 0, '2024-2025-1', '2025-12-29 04:53:10');

-- ----------------------------
-- Table structure for score
-- ----------------------------
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score`  (
  `score_id` bigint NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
  `selection_id` bigint NOT NULL COMMENT '选课记录ID',
  `usual_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '平时成绩',
  `midterm_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '期中成绩',
  `final_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '期末成绩',
  `total_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '总评成绩',
  `gpa` decimal(3, 2) NULL DEFAULT NULL COMMENT '绩点',
  `usual_percent` int NULL DEFAULT 30 COMMENT '平时成绩占比%',
  `midterm_percent` int NULL DEFAULT 0 COMMENT '期中成绩占比%',
  `final_percent` int NULL DEFAULT 70 COMMENT '期末成绩占比%',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态:0未录入 1已保存 2已提交 3已发布',
  `input_by` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '录入人',
  `input_time` datetime NULL DEFAULT NULL COMMENT '录入时间',
  `submit_time` datetime NULL DEFAULT NULL COMMENT '提交时间',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注(缓考/缺考/作弊等)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`score_id`) USING BTREE,
  UNIQUE INDEX `selection_id`(`selection_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '成绩表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of score
-- ----------------------------
INSERT INTO `score` VALUES (1, 20, 85.00, NULL, 80.00, 56.00, 0.00, 30, 0, 70, 3, 'T001', '2024-01-08 10:00:00', '2024-01-10 10:00:00', '2024-01-15 10:00:00', '', '2025-12-29 04:53:10', '2025-12-29 13:13:53');
INSERT INTO `score` VALUES (6, 46, 0.00, NULL, 0.00, 0.00, 0.00, 30, 0, 70, 1, NULL, '2026-01-02 02:58:54', NULL, NULL, NULL, '2026-01-02 02:58:54', '2026-01-02 02:58:54');

-- ----------------------------
-- Table structure for semester
-- ----------------------------
DROP TABLE IF EXISTS `semester`;
CREATE TABLE `semester`  (
  `semester_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期编号(如2024-2025-1)',
  `semester_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学期名称',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `week_count` int NULL DEFAULT 18 COMMENT '教学周数',
  `selection_start` datetime NULL DEFAULT NULL COMMENT '选课开始时间',
  `selection_end` datetime NULL DEFAULT NULL COMMENT '选课结束时间',
  `is_current` tinyint NULL DEFAULT 0 COMMENT '是否当前学期:1是 0否',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`semester_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学期表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of semester
-- ----------------------------
INSERT INTO `semester` VALUES ('2024-2025-1', '2024-2025学年第一学期', '2024-03-01', '2024-06-30', 18, '2024-02-20 08:00:00', '2024-03-10 23:59:59', 0, '2026-01-02 01:34:40');
INSERT INTO `semester` VALUES ('2024-2025-2', '2024-2025学年第二学期', '2024-09-01', '2025-01-31', 18, '2024-08-20 08:00:00', '2024-09-10 23:59:59', 0, '2026-01-02 01:34:40');
INSERT INTO `semester` VALUES ('2025-2026-1', '2025-2026学年第一学期', '2025-03-01', '2025-06-30', 18, '2025-02-20 08:00:00', '2025-03-10 23:59:59', 0, '2026-01-02 01:34:40');
INSERT INTO `semester` VALUES ('2025-2026-2', '2025-2026学年第二学期', '2025-09-01', '2026-01-31', 18, '2025-08-20 08:00:00', '2025-09-10 23:59:59', 1, '2026-01-02 01:34:40');
INSERT INTO `semester` VALUES ('2026-2027-1', '2026-2027学年第一学期', '2026-03-01', '2026-06-30', 18, '2026-02-20 08:00:00', '2026-03-10 23:59:59', 0, '2026-01-02 01:34:40');

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `stu_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学号',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `stu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `gender` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别:M男/F女',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生日期',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `class_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家庭住址',
  `enrollment_date` date NULL DEFAULT NULL COMMENT '入学日期',
  `graduation_date` date NULL DEFAULT NULL COMMENT '预计毕业日期',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:1在读 2休学 3退学 4毕业',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码(BCrypt加密)',
  PRIMARY KEY (`stu_id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  UNIQUE INDEX `id_card`(`id_card` ASC) USING BTREE,
  INDEX `idx_class`(`class_id` ASC) USING BTREE,
  INDEX `idx_name`(`stu_name` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES ('2022010101', 14, '王大力', 'M', '2004-04-12', '130102200404120088', '20220101', '1', '1', '河北省邢台市', '2022-09-01', '2026-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 14:28:14', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2022010102', 15, '张小燕', 'F', '2004-08-08', '130102200408080099', '20220101', '13900000009', 'zhangxy@stu.edu.cn', '河北省衡水市', '2022-09-01', '2026-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2022010103', 16, '刘大伟', 'M', '2004-12-20', '130102200412200100', '20220101', '13900000010', 'liudw@stu.edu.cn', '河北省沧州市', '2022-09-01', '2026-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023001001', 0, 'XiaoMei', 'M', NULL, NULL, 'CLS002', '13800001001', 'zs@edu.com', NULL, NULL, NULL, 1, '2026-01-02 00:04:45', '2026-01-02 00:04:45', NULL);
INSERT INTO `student` VALUES ('2023010101', 7, '赵小明', 'M', '2005-03-15', '130102200503150011', '20230101', '13900000001', 'zhaoxm@stu.edu.cn', '河北省石家庄市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010102', 8, '钱小红', 'F', '2005-07-22', '130102200507220022', '20230101', '13900000002', 'qianxh@stu.edu.cn', '河北省保定市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010103', 9, '孙小刚', 'M', '2005-01-08', '130102200501080033', '20230101', '13900000003', 'sunxg@stu.edu.cn', '河北省唐山市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010104', 10, '李小华', 'M', '2005-05-18', '130102200505180044', '20230101', '13900000004', 'lixh@stu.edu.cn', '河北省邯郸市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010105', 11, '周小美', 'F', '2005-09-30', '130102200509300055', '20230101', '13900000005', 'zhouxm@stu.edu.cn', '河北省廊坊市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010201', 12, '吴小强', 'M', '2005-02-14', '130102200502140066', '20230102', '13900000006', 'wuxq@stu.edu.cn', '河北省秦皇岛市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `student` VALUES ('2023010202', 13, '郑小丽', 'F', '2005-11-25', '130102200511250077', '20230102', '13900000007', 'zhengxl@stu.edu.cn', '河北省张家口市', '2023-09-01', '2027-06-30', 1, '2025-12-29 04:53:10', '2025-12-29 13:54:21', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');

-- ----------------------------
-- Table structure for student_course
-- ----------------------------
DROP TABLE IF EXISTS `student_course`;
CREATE TABLE `student_course`  (
  `student_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学号',
  `course_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程编号',
  PRIMARY KEY (`student_id`, `course_id`) USING BTREE,
  INDEX `idx_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_course`(`course_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生-课程关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_course
-- ----------------------------
INSERT INTO `student_course` VALUES ('2022010101', 'C004');
INSERT INTO `student_course` VALUES ('2022010101', 'C007');
INSERT INTO `student_course` VALUES ('2022010101', 'C009');
INSERT INTO `student_course` VALUES ('2022010101', 'C010');
INSERT INTO `student_course` VALUES ('2022010101', 'C015');
INSERT INTO `student_course` VALUES ('2022010102', 'C003');
INSERT INTO `student_course` VALUES ('2022010102', 'C005');
INSERT INTO `student_course` VALUES ('2022010102', 'C007');
INSERT INTO `student_course` VALUES ('2022010102', 'C009');
INSERT INTO `student_course` VALUES ('2022010102', 'C013');
INSERT INTO `student_course` VALUES ('2022010102', 'C017');
INSERT INTO `student_course` VALUES ('2022010102', 'C019');
INSERT INTO `student_course` VALUES ('2022010102', 'C020');
INSERT INTO `student_course` VALUES ('2022010103', 'C003');
INSERT INTO `student_course` VALUES ('2022010103', 'C007');
INSERT INTO `student_course` VALUES ('2022010103', 'C015');
INSERT INTO `student_course` VALUES ('2022010103', 'C017');
INSERT INTO `student_course` VALUES ('2022010103', 'C018');
INSERT INTO `student_course` VALUES ('2023010101', 'C001');
INSERT INTO `student_course` VALUES ('2023010101', 'C002');
INSERT INTO `student_course` VALUES ('2023010101', 'C004');
INSERT INTO `student_course` VALUES ('2023010101', 'C006');
INSERT INTO `student_course` VALUES ('2023010101', 'C007');
INSERT INTO `student_course` VALUES ('2023010101', 'C009');
INSERT INTO `student_course` VALUES ('2023010101', 'C013');
INSERT INTO `student_course` VALUES ('2023010101', 'C014');
INSERT INTO `student_course` VALUES ('2023010101', 'C017');
INSERT INTO `student_course` VALUES ('2023010101', 'C019');
INSERT INTO `student_course` VALUES ('2023010102', 'C001');
INSERT INTO `student_course` VALUES ('2023010102', 'C003');
INSERT INTO `student_course` VALUES ('2023010102', 'C006');
INSERT INTO `student_course` VALUES ('2023010102', 'C007');
INSERT INTO `student_course` VALUES ('2023010102', 'C009');
INSERT INTO `student_course` VALUES ('2023010102', 'C012');
INSERT INTO `student_course` VALUES ('2023010102', 'C014');
INSERT INTO `student_course` VALUES ('2023010102', 'C015');
INSERT INTO `student_course` VALUES ('2023010102', 'C016');
INSERT INTO `student_course` VALUES ('2023010102', 'C017');
INSERT INTO `student_course` VALUES ('2023010102', 'C019');
INSERT INTO `student_course` VALUES ('2023010102', 'C020');
INSERT INTO `student_course` VALUES ('2023010103', 'C006');
INSERT INTO `student_course` VALUES ('2023010103', 'C008');
INSERT INTO `student_course` VALUES ('2023010103', 'C010');
INSERT INTO `student_course` VALUES ('2023010103', 'C011');
INSERT INTO `student_course` VALUES ('2023010103', 'C012');
INSERT INTO `student_course` VALUES ('2023010103', 'C014');
INSERT INTO `student_course` VALUES ('2023010103', 'C015');
INSERT INTO `student_course` VALUES ('2023010104', 'C001');
INSERT INTO `student_course` VALUES ('2023010104', 'C003');
INSERT INTO `student_course` VALUES ('2023010104', 'C004');
INSERT INTO `student_course` VALUES ('2023010104', 'C005');
INSERT INTO `student_course` VALUES ('2023010104', 'C006');
INSERT INTO `student_course` VALUES ('2023010104', 'C007');
INSERT INTO `student_course` VALUES ('2023010104', 'C011');
INSERT INTO `student_course` VALUES ('2023010104', 'C012');
INSERT INTO `student_course` VALUES ('2023010104', 'C014');
INSERT INTO `student_course` VALUES ('2023010104', 'C016');
INSERT INTO `student_course` VALUES ('2023010104', 'C018');
INSERT INTO `student_course` VALUES ('2023010104', 'C020');
INSERT INTO `student_course` VALUES ('2023010105', 'C002');
INSERT INTO `student_course` VALUES ('2023010105', 'C003');
INSERT INTO `student_course` VALUES ('2023010105', 'C006');
INSERT INTO `student_course` VALUES ('2023010105', 'C008');
INSERT INTO `student_course` VALUES ('2023010105', 'C009');
INSERT INTO `student_course` VALUES ('2023010105', 'C010');
INSERT INTO `student_course` VALUES ('2023010105', 'C011');
INSERT INTO `student_course` VALUES ('2023010105', 'C012');
INSERT INTO `student_course` VALUES ('2023010105', 'C016');
INSERT INTO `student_course` VALUES ('2023010201', 'C001');
INSERT INTO `student_course` VALUES ('2023010201', 'C003');
INSERT INTO `student_course` VALUES ('2023010201', 'C004');
INSERT INTO `student_course` VALUES ('2023010201', 'C005');
INSERT INTO `student_course` VALUES ('2023010201', 'C007');
INSERT INTO `student_course` VALUES ('2023010201', 'C008');
INSERT INTO `student_course` VALUES ('2023010201', 'C009');
INSERT INTO `student_course` VALUES ('2023010201', 'C015');
INSERT INTO `student_course` VALUES ('2023010201', 'C016');
INSERT INTO `student_course` VALUES ('2023010201', 'C018');
INSERT INTO `student_course` VALUES ('2023010201', 'C019');
INSERT INTO `student_course` VALUES ('2023010202', 'C003');
INSERT INTO `student_course` VALUES ('2023010202', 'C009');
INSERT INTO `student_course` VALUES ('2023010202', 'C012');
INSERT INTO `student_course` VALUES ('2023010202', 'C014');
INSERT INTO `student_course` VALUES ('2023010202', 'C017');

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '操作用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `status` tinyint NULL DEFAULT NULL COMMENT '状态:1成功 0失败',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '错误信息',
  `operation_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_time`(`operation_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名(学号/工号)',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色:ADMIN/TEACHER/STUDENT',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:1启用 0禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$Rp9L9uiCD6szk88NEMrv1.4ZN0Pi02ChmYRrCPmN7eBlCYS.3L6MG', '系统管理员', 'ADMIN', NULL, 1, '2025-12-29 04:53:09', '2025-12-29 04:53:09');
INSERT INTO `sys_user` VALUES (2, 'T001', '$2a$10$ZYptEYErEg7FN0vx/OPDPeHdUub63pNIzwdnwBrsQHBimd8kccrm2', '王建国', 'TEACHER', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (3, 'T002', '$2a$10$cevyD8sGKxfpqnjzBvvdkuI1qZGPJUGtj4eSG2E2z/7vTFKeTTWyq', '李秀英', 'TEACHER', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (4, 'T003', '$2a$10$r8dCLjiI9X06KM1pHT6rOuz4dDBuIAsFJ7B0rdVOHE4jjvsmTNmlK', '张伟', 'TEACHER', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (5, 'T004', '$2a$10$zjX61RnHTzQMooGSBPimCepONveEpPw2pKacBv9RYBBmsiJnPwz2.', '刘芳', 'TEACHER', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (6, 'T005', '$2a$10$Sh4szCO.as2m3srshbR/QOJ..6WHlSykVGKiTsadB9m/bpML1CgnW', '陈明', 'TEACHER', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (7, '2023010101', '$2a$10$KBJA1RDKHfgtjiwIvQMdwe3urtM1aqimGrcOcOF6I12LsV.V4qi8y', '赵小明', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (8, '2023010102', '$2a$10$IMtWhqYMiL4szwQ8aXdR3uGlwU.bic1l.2HaF4Yfu/8dbC2AvgnoS', '钱小红', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (9, '2023010103', '$2a$10$asUIrDPLreD0gUcMfliA5OKLqKLmb9IjD8Y8.Z97A77rKCWX5HcgW', '孙小刚', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (10, '2023010104', '$2a$10$k8miXK60mT2hX9Oym1NegunxXMV7YMMQyoEtujPoqhsCawhlcSwV.', '李小华', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (11, '2023010105', '$2a$10$rbDVDGZSVDwwMRO89Dn8ruUMxivmWbmL4jWJflHektbIJMe.J.my2', '周小美', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (12, '2023010201', '$2a$10$EOgn2FGOOtehiLPue3hzQuO26HbzpQEgz8mFj3eX7AzsSfiFE3PAS', '吴小强', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (13, '2023010202', '$2a$10$KGOjMjBzkOuHZGrGYTGovOdWLIkHpZ7tvZ0hO5z.g.oRamXNbQc3.', '郑小丽', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (14, '2022010101', '$2a$10$erjC/Wi5Ewn1Ll1ZiMLYDOWKUpWg8t1xdyuiI4O1C66tw6aDGqy02', '王大力', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (15, '2022010102', '$2a$10$gStkQV5ePS8j4s4TRMw9zuDbtZsNQvjqvR7CYmgxLzeS/iTI3PbPe', '张小燕', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');
INSERT INTO `sys_user` VALUES (16, '2022010103', '$2a$10$VAG2VfJijVds3GRTL73Dmu/bVnHoHdFklcV8qk59HUfcigtZEuoX6', '刘大伟', 'STUDENT', NULL, 1, '2025-12-29 04:53:10', '2025-12-29 04:53:10');

-- ----------------------------
-- Table structure for teacher
-- ----------------------------
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`  (
  `teacher_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '工号',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `teacher_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `gender` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别:M男/F女',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生日期',
  `college_id` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属学院',
  `title` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职称:教授/副教授/讲师/助教',
  `education` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历:博士/硕士/学士',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `office` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '办公室',
  `teach_course` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教授的课程方向或名称',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码(BCrypt加密)',
  PRIMARY KEY (`teacher_id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_college`(`college_id` ASC) USING BTREE,
  INDEX `idx_name`(`teacher_name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher
-- ----------------------------
INSERT INTO `teacher` VALUES ('T001', 2, '王建国', 'M', '1975-03-15', '01', '教授', '博士', '13800000001', 'wangjg@edu.cn', 'A楼301', '高等数学,程序设计基础,Java程序设计,Python程序设计,软件工程', '2025-12-29 04:53:10', '2026-01-02 01:01:36', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `teacher` VALUES ('T002', 3, '李秀英', 'F', '1980-07-22', '01', '副教授', '博士', '13800000002', 'lixy@edu.cn', 'A楼302', '数据库原理,思想道德与法治', '2025-12-29 04:53:10', '2026-01-02 01:01:36', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `teacher` VALUES ('T003', 4, '张伟', 'M', '1985-11-08', '01', '讲师', '硕士', '13800000003', 'zhangw@edu.cn', 'A楼303', '程序设计基础,计算机网络,Web前端开发,体育', '2025-12-29 04:53:10', '2026-01-02 01:01:36', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `teacher` VALUES ('T004', 5, '刘芳', 'F', '1982-05-18', '05', '副教授', '硕士', '13800000004', 'liuf@edu.cn', 'B楼201', '大学英语', '2025-12-29 04:53:10', '2026-01-02 01:01:36', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');
INSERT INTO `teacher` VALUES ('T005', 6, '陈明', 'M', '1978-09-30', '01', '教授', '博士', '13800000005', 'chenm@edu.cn', 'A楼305', '高等数学,数据结构,操作系统', '2025-12-29 04:53:10', '2026-01-02 01:01:36', '$2a$10$N.zmdr9k7uOLQX.gU.RiYOY7U6kThX2gYvJJHTeFO.JrGIJpg/Gxm');

-- ----------------------------
-- Table structure for teacher_course
-- ----------------------------
DROP TABLE IF EXISTS `teacher_course`;
CREATE TABLE `teacher_course`  (
  `teacher_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '教师工号',
  `course_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程编号',
  PRIMARY KEY (`teacher_id`, `course_id`) USING BTREE,
  INDEX `idx_teacher`(`teacher_id` ASC) USING BTREE,
  INDEX `idx_course`(`course_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师-课程关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher_course
-- ----------------------------
INSERT INTO `teacher_course` VALUES ('T001', 'C001');
INSERT INTO `teacher_course` VALUES ('T001', 'C007');
INSERT INTO `teacher_course` VALUES ('T001', 'C008');
INSERT INTO `teacher_course` VALUES ('T001', 'C013');
INSERT INTO `teacher_course` VALUES ('T001', 'C015');
INSERT INTO `teacher_course` VALUES ('T002', 'C010');
INSERT INTO `teacher_course` VALUES ('T002', 'C017');
INSERT INTO `teacher_course` VALUES ('T003', 'C007');
INSERT INTO `teacher_course` VALUES ('T003', 'C011');
INSERT INTO `teacher_course` VALUES ('T003', 'C014');
INSERT INTO `teacher_course` VALUES ('T003', 'C018');
INSERT INTO `teacher_course` VALUES ('T004', 'C003');
INSERT INTO `teacher_course` VALUES ('T005', 'C001');
INSERT INTO `teacher_course` VALUES ('T005', 'C009');
INSERT INTO `teacher_course` VALUES ('T005', 'C012');

SET FOREIGN_KEY_CHECKS = 1;
