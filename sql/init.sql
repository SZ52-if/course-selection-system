-- 创建数据库
CREATE DATABASE IF NOT EXISTS course_selection DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE course_selection;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `role` ENUM('ADMIN', 'STUDENT', 'TEACHER') NOT NULL,
    `department` VARCHAR(100),
    `max_credits` INT DEFAULT 30 COMMENT '学生最大可选学分',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `code` VARCHAR(20) UNIQUE COMMENT '课程编号',
    `teacher_id` BIGINT NOT NULL,
    `credits` INT NOT NULL DEFAULT 2,
    `capacity` INT NOT NULL DEFAULT 30 COMMENT '课程容量',
    `enrolled` INT NOT NULL DEFAULT 0 COMMENT '已选人数',
    `semester` VARCHAR(20) DEFAULT '2025-2026-2',
    `classroom` VARCHAR(50) COMMENT '上课教室',
    `schedule` VARCHAR(100) COMMENT '上课时间，如"周一 1-2节"',
    `description` TEXT COMMENT '课程描述',
    `status` ENUM('OPEN', 'CLOSED', 'FULL') DEFAULT 'OPEN',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`teacher_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 选课表
CREATE TABLE IF NOT EXISTS `selection` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `student_id` BIGINT NOT NULL,
    `course_id` BIGINT NOT NULL,
    `grade` DECIMAL(4,1) DEFAULT NULL COMMENT '成绩',
    `selected_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `status` ENUM('SELECTED', 'DROPPED', 'COMPLETED') DEFAULT 'SELECTED',
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    FOREIGN KEY (`student_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`course_id`) REFERENCES `course`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认管理员 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`) VALUES
('admin', 'admin123', '系统管理员', 'ADMIN', '教务处');

-- 插入示例教师 (密码: teacher123)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`) VALUES
('t001', 'teacher123', '张教授', 'TEACHER', '计算机学院'),
('t002', 'teacher123', '李教授', 'TEACHER', '数学学院'),
('t003', 'teacher123', '王教授', 'TEACHER', '外语学院');

-- 插入示例学生 (密码: student123)
INSERT INTO `user` (`username`, `password`, `name`, `role`, `department`, `max_credits`) VALUES
('s001', 'student123', '张三', 'STUDENT', '计算机学院', 30),
('s002', 'student123', '李四', 'STUDENT', '数学学院', 28),
('s003', 'student123', '王五', 'STUDENT', '外语学院', 32);

-- 插入示例课程
INSERT INTO `course` (`name`, `code`, `teacher_id`, `credits`, `capacity`, `semester`, `classroom`, `schedule`, `description`) VALUES
('Java程序设计', 'CS101', 2, 3, 60, '2025-2026-2', '教学楼A301', '周一 1-2节', '学习Java语言基础与高级特性'),
('数据结构与算法', 'CS102', 2, 4, 50, '2025-2026-2', '教学楼A302', '周二 3-4节', '掌握常用数据结构与算法设计'),
('高等数学', 'MATH201', 3, 4, 45, '2025-2026-2', '教学楼B101', '周三 1-2节', '微积分与线性代数进阶'),
('概率论与数理统计', 'MATH202', 3, 3, 50, '2025-2026-2', '教学楼B102', '周四 5-6节', '概率统计基础理论与应用'),
('大学英语', 'ENG101', 4, 2, 80, '2025-2026-2', '教学楼C201', '周五 1-2节', '提高英语综合应用能力'),
('数据库原理', 'CS201', 2, 3, 40, '2025-2026-2', '教学楼A303', '周一 3-4节', '关系数据库理论与SQL实践');

-- 插入示例选课记录
INSERT INTO `selection` (`student_id`, `course_id`, `grade`) VALUES
(4, 1, 85.5),
(4, 6, NULL),
(5, 3, 92.0),
(5, 4, NULL),
(6, 5, 78.0);

-- 公告表
CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `publisher_id` BIGINT NOT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`publisher_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入示例公告
INSERT INTO `notice` (`title`, `content`, `publisher_id`) VALUES
('欢迎使用学生选课系统', '新学期选课已经开始，请同学们在规定时间内完成选课。如有问题请联系教务处。', 1),
('选课时间安排', '补退选时间为第1-2周，请同学们合理安排选课时间。', 1);
