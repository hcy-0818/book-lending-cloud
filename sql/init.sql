-- ============================================
-- 图书借阅交流小程序 - 数据库初始化脚本
-- 数据库: book_lend
-- ============================================

CREATE DATABASE IF NOT EXISTS book_lend DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE book_lend;

-- ----------------------------
-- 1. 管理员表
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` BIGINT NOT NULL COMMENT '管理员ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `password` VARCHAR(128) NOT NULL COMMENT '密码(MD5加密)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 默认管理员: admin / admin123 (MD5: 0192023a7bbd73250516f069df18b500)
INSERT INTO `admin` (`id`, `username`, `password`) VALUES (1, 'admin', '0192023a7bbd73250516f069df18b500');

-- ----------------------------
-- 2. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL COMMENT '用户ID',
  `name` VARCHAR(64) DEFAULT '微信用户' COMMENT '姓名',
  `student_no` VARCHAR(32) DEFAULT '' COMMENT '学号',
  `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
  `openid` VARCHAR(128) DEFAULT '' COMMENT '微信openid',
  `avatar` VARCHAR(512) DEFAULT '' COMMENT '头像URL',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除(0未删除 1已删除)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 3. 书籍表
-- ----------------------------
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
  `id` BIGINT NOT NULL COMMENT '书籍ID',
  `name` VARCHAR(256) NOT NULL COMMENT '书名',
  `publisher` VARCHAR(128) DEFAULT '' COMMENT '出版社',
  `author` VARCHAR(128) DEFAULT '' COMMENT '作者',
  `image` VARCHAR(512) DEFAULT '' COMMENT '封面图片',
  `description` TEXT COMMENT '书籍介绍',
  `area` VARCHAR(128) DEFAULT '' COMMENT '所在区域',
  `location` VARCHAR(256) DEFAULT '' COMMENT '具体位置',
  `stock` INT DEFAULT 1 COMMENT '库存量',
  `category` VARCHAR(64) DEFAULT '' COMMENT '分类',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除(0未删除 1已删除)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书籍表';

-- ----------------------------
-- 4. 借书表
-- ----------------------------
DROP TABLE IF EXISTS `jieshu`;
CREATE TABLE `jieshu` (
  `id` BIGINT NOT NULL COMMENT '借阅ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '书籍ID',
  `borrow_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
  `return_time` DATETIME DEFAULT NULL COMMENT '归还时间',
  `status` TINYINT DEFAULT 0 COMMENT '状态(0借阅中 1已归还)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借书表';

-- ----------------------------
-- 5. 评论表
-- ----------------------------
DROP TABLE IF EXISTS `pinglun`;
CREATE TABLE `pinglun` (
  `id` BIGINT NOT NULL COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '书籍ID',
  `content` VARCHAR(1024) NOT NULL COMMENT '评论内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ----------------------------
-- 6. 点赞表
-- ----------------------------
DROP TABLE IF EXISTS `dianzan`;
CREATE TABLE `dianzan` (
  `id` BIGINT NOT NULL COMMENT '点赞ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `discuss_comment_id` BIGINT NOT NULL COMMENT '讨论评论ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_comment` (`user_id`, `discuss_comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- ----------------------------
-- 7. 公告表
-- ----------------------------
DROP TABLE IF EXISTS `gonggao`;
CREATE TABLE `gonggao` (
  `id` BIGINT NOT NULL COMMENT '公告ID',
  `title` VARCHAR(256) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ----------------------------
-- 8. 讨论主题表
-- ----------------------------
DROP TABLE IF EXISTS `discuss_topic`;
CREATE TABLE `discuss_topic` (
  `id` BIGINT NOT NULL COMMENT '主题ID',
  `title` VARCHAR(256) NOT NULL COMMENT '主题标题',
  `category` VARCHAR(64) NOT NULL COMMENT '分类(兴趣小组/学术探讨/寻章摘句)',
  `image` VARCHAR(512) DEFAULT '' COMMENT '封面图片',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论主题表';

-- ----------------------------
-- 9. 讨论评论表
-- ----------------------------
DROP TABLE IF EXISTS `discuss_comment`;
CREATE TABLE `discuss_comment` (
  `id` BIGINT NOT NULL COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `topic_id` BIGINT NOT NULL COMMENT '主题ID',
  `content` VARCHAR(1024) NOT NULL COMMENT '评论内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_topic_id` (`topic_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='讨论评论表';

-- ----------------------------
-- 10. 收藏表
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '书籍ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_book` (`user_id`, `book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- ----------------------------
-- 11. 轮播图表
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` BIGINT NOT NULL COMMENT '轮播图ID',
  `image_url` VARCHAR(512) NOT NULL COMMENT '图片URL',
  `link_url` VARCHAR(512) DEFAULT '' COMMENT '跳转链接',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- ----------------------------
-- 12. 借阅须知表
-- ----------------------------
DROP TABLE IF EXISTS `borrow_rules`;
CREATE TABLE `borrow_rules` (
  `id` BIGINT NOT NULL COMMENT '须知ID',
  `title` VARCHAR(256) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅须知表';

-- ============================================
-- 初始测试数据
-- ============================================

-- 测试书籍数据
INSERT INTO `book` (`id`, `name`, `publisher`, `author`, `description`, `area`, `location`, `stock`, `category`) VALUES
(1800000000000000001, '软件工程导论', '清华大学出版社', '张海藩', '全面系统地介绍了软件工程的概念、原理和典型的方法学，包括软件生命周期各阶段的任务、过程、结构化方法和面向对象方法。', 'A区-计算机科学', 'A-3-12-05', 5, '计算机科学'),
(1800000000000000002, '数据结构与算法分析', '机械工业出版社', 'Mark Allen Weiss', '本书是数据结构和算法分析的经典教材，使用Java语言描述，详细讲解了各种数据结构和算法的设计与分析。', 'A区-计算机科学', 'A-3-12-06', 3, '计算机科学'),
(1800000000000000003, '深入理解Java虚拟机', '机械工业出版社', '周志明', '全面讲解JVM的工作原理、内存管理、类加载机制、编译优化等内容，是Java开发者进阶必读。', 'A区-计算机科学', 'A-3-13-01', 4, '编程语言'),
(1800000000000000004, 'Spring实战', '人民邮电出版社', 'Craig Walls', '全面介绍Spring框架的核心特性和实战应用，涵盖Spring Boot、Spring Data、Spring Security等。', 'A区-计算机科学', 'A-3-13-02', 6, '编程语言'),
(1800000000000000005, '算法导论', '机械工业出版社', 'Thomas H. Cormen', '计算机科学领域最经典的算法教材，全面介绍了各种算法的设计与分析方法。', 'A区-计算机科学', 'A-3-14-01', 3, '计算机科学'),
(1800000000000000006, '计算机组成原理', '高等教育出版社', '唐朔飞', '系统介绍计算机各个组成部分的工作原理和设计方法，是计算机专业核心课程教材。', 'B区-计算机硬件', 'B-2-05-01', 5, '计算机硬件'),
(1800000000000000007, '计算机网络：自顶向下方法', '机械工业出版社', 'James F. Kurose', '以自顶向下的方式介绍计算机网络的原理和协议，内容生动易懂。', 'B区-计算机网络', 'B-2-06-01', 4, '计算机网络'),
(1800000000000000008, '设计模式：可复用面向对象软件的基础', '机械工业出版社', 'GoF', '面向对象设计的经典之作，介绍了23种常用的设计模式。', 'A区-计算机科学', 'A-3-15-01', 4, '软件设计');

-- 测试公告数据
INSERT INTO `gonggao` (`id`, `title`, `content`) VALUES
(1800000000000000101, '图书馆开放时间调整通知', '自2026年7月1日起，图书馆开放时间调整为：周一至周五 8:00-22:00，周六周日 9:00-21:00。'),
(1800000000000000102, '借阅规则更新', '每位读者最多同时借阅5本书，借阅期限为14天，到期后可续借一次。超期未还将暂停借阅权限。');

-- 测试借阅须知数据
INSERT INTO `borrow_rules` (`id`, `title`, `content`) VALUES
(1800000000000000201, '借阅数量', '每位读者最多可同时借阅5本书籍。'),
(1800000000000000202, '借阅期限', '每本书借阅期限为14天，可续借一次，续借期限为7天。'),
(1800000000000000203, '超期处理', '超期未还将暂停借阅权限，每超期一天将限制借阅一天。');

-- 测试讨论主题
INSERT INTO `discuss_topic` (`id`, `title`, `category`, `image`) VALUES
(1800000000000000301, 'Java并发编程技巧分享', '兴趣小组', ''),
(1800000000000000302, '微服务架构最佳实践', '学术探讨', ''),
(1800000000000000303, '经典算法题每日一练', '寻章摘句', ''),
(1800000000000000304, 'Spring Boot 3.x新特性讨论', '学术探讨', '');
