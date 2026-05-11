-- ============================================================
-- 校园论坛数据库完整初始化脚本
-- 整合所有表结构 + 初始数据
-- 执行方式：mysql -u root -p < sql/init.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS shengda;
USE shengda;

-- ============================================================
-- 1. 核心表
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `user_name` VARCHAR(50) PRIMARY KEY COMMENT '用户名',
    `user_password` VARCHAR(100) NOT NULL COMMENT '密码',
    `user_register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `user_email` VARCHAR(100) COMMENT '邮箱',
    `user_gender` VARCHAR(10) COMMENT '性别',
    `user_bio` VARCHAR(200) COMMENT '个人签名',
    `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin/boss/user',
    `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态：active/disabled',
    `continuous_checkin_days` INT DEFAULT 0 COMMENT '连续签到天数',
    `last_checkin_date` DATE DEFAULT NULL COMMENT '上次签到日期',
    `user_prompt_json` TEXT COMMENT '用户画像JSON',
    `last_prompt_update_time` DATETIME DEFAULT NULL COMMENT 'Prompt更新时间',
    `points` INT DEFAULT 0 COMMENT '积分',
    `level` VARCHAR(20) DEFAULT 'bronze' COMMENT '等级：bronze/silver/gold/diamond'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 树洞匿名帖表
CREATE TABLE IF NOT EXISTS `tree_hole` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '树洞ID',
    `content` TEXT NOT NULL COMMENT '树洞内容',
    `user_name` VARCHAR(50) NOT NULL COMMENT '发布用户',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `view_count` INT DEFAULT 0 COMMENT '浏览数',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞匿名帖';

-- 树洞回复表
CREATE TABLE IF NOT EXISTS `tree_hole_reply` (
    `reply_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '回复ID',
    `content` TEXT NOT NULL COMMENT '回复内容',
    `user_name` VARCHAR(50) NOT NULL COMMENT '回复用户',
    `tree_hole_id` INT NOT NULL COMMENT '关联树洞ID',
    `parent_reply_id` INT DEFAULT NULL COMMENT '父回复ID',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (`tree_hole_id`) REFERENCES `tree_hole`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞回复表';

-- 帖子表
CREATE TABLE IF NOT EXISTS `tie` (
    `tie_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '帖子ID',
    `tie_title` VARCHAR(200) NOT NULL COMMENT '帖子标题',
    `tie_content` TEXT NOT NULL COMMENT '帖子内容',
    `tie_create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `user_name` VARCHAR(50) NOT NULL COMMENT '发帖用户名',
    `tie_image` VARCHAR(255) COMMENT '图片路径',
    `tie_type` VARCHAR(20) DEFAULT 'academic' COMMENT '帖子类型',
    `product_id` INT COMMENT '关联商品ID',
    `is_anonymous` TINYINT(1) DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
    `is_pinned` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
    `is_featured` TINYINT(1) DEFAULT 0 COMMENT '是否精华：0-否，1-是',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

-- 回复表
CREATE TABLE IF NOT EXISTS `reply` (
    `reply_id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '回复ID',
    `reply_content` TEXT NOT NULL COMMENT '回复内容',
    `reply_create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
    `user_name` VARCHAR(50) NOT NULL COMMENT '回复用户名',
    `tie_id` INT NOT NULL COMMENT '关联帖子ID',
    `parent_reply_id` INT DEFAULT NULL COMMENT '父回复ID（嵌套回复）',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回复表';

-- ============================================================
-- 2. 互动表
-- ============================================================

-- 帖子点赞表
CREATE TABLE IF NOT EXISTS `post_like` (
    `like_id` INT AUTO_INCREMENT PRIMARY KEY,
    `tie_id` INT NOT NULL,
    `user_name` VARCHAR(50) NOT NULL,
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_tie_user` (`tie_id`, `user_name`),
    INDEX `idx_tie_id` (`tie_id`),
    INDEX `idx_user_name` (`user_name`),
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

-- 帖子浏览记录表
CREATE TABLE IF NOT EXISTS `post_view` (
    `view_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `tie_id` INT NOT NULL,
    `user_name` VARCHAR(50) COMMENT '浏览用户（可为空）',
    `view_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_tie_id` (`tie_id`),
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子浏览记录表';

-- 帖子收藏表
CREATE TABLE IF NOT EXISTS `post_favorite` (
    `favorite_id` INT AUTO_INCREMENT PRIMARY KEY,
    `tie_id` INT NOT NULL,
    `user_name` VARCHAR(50) NOT NULL,
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_tie_user` (`tie_id`, `user_name`),
    KEY `idx_user` (`user_name`),
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子收藏表';

-- 回复点赞表
CREATE TABLE IF NOT EXISTS `reply_like` (
    `like_id` INT AUTO_INCREMENT PRIMARY KEY,
    `reply_id` INT NOT NULL,
    `user_name` VARCHAR(50) NOT NULL,
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_reply_user` (`reply_id`, `user_name`),
    KEY `idx_user` (`user_name`),
    FOREIGN KEY (`reply_id`) REFERENCES `reply`(`reply_id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回复点赞表';

-- 消息通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `notification_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_name` VARCHAR(50) NOT NULL,
    `type` VARCHAR(20) NOT NULL COMMENT '类型：reply/like/mention/system',
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `related_id` INT COMMENT '关联ID',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_user` (`user_name`),
    KEY `idx_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- ============================================================
-- 3. @提及 & 标签系统
-- ============================================================

-- @提及表
CREATE TABLE IF NOT EXISTS `post_mention` (
    `mention_id` INT AUTO_INCREMENT PRIMARY KEY,
    `tie_id` INT NOT NULL,
    `reply_id` INT DEFAULT NULL COMMENT '回复中的@',
    `mentioned_user` VARCHAR(50) NOT NULL,
    `is_read` TINYINT(1) DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_mentioned_user` (`mentioned_user`),
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子@提及表';

-- 标签表
CREATE TABLE IF NOT EXISTS `tag` (
    `tag_id` INT AUTO_INCREMENT PRIMARY KEY,
    `tag_name` VARCHAR(50) NOT NULL UNIQUE,
    `post_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 帖子标签关联表
CREATE TABLE IF NOT EXISTS `post_tag` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `tie_id` INT NOT NULL,
    `tag_id` INT NOT NULL,
    UNIQUE KEY `uk_tie_tag` (`tie_id`, `tag_id`),
    FOREIGN KEY (`tie_id`) REFERENCES `tie`(`tie_id`) ON DELETE CASCADE,
    FOREIGN KEY (`tag_id`) REFERENCES `tag`(`tag_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子标签关联表';

-- ============================================================
-- 4. 私信系统
-- ============================================================

CREATE TABLE IF NOT EXISTS `private_message` (
    `message_id` INT AUTO_INCREMENT PRIMARY KEY,
    `sender_name` VARCHAR(50) NOT NULL,
    `receiver_name` VARCHAR(50) NOT NULL,
    `message_content` TEXT NOT NULL,
    `message_type` VARCHAR(20) DEFAULT 'text' COMMENT 'text/image/product',
    `product_id` INT COMMENT '关联商品ID',
    `is_read` TINYINT(1) DEFAULT 0,
    `send_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_sender_receiver` (`sender_name`, `receiver_name`),
    INDEX `idx_receiver` (`receiver_name`),
    INDEX `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信消息表';

-- ============================================================
-- 5. 文件上传
-- ============================================================

CREATE TABLE IF NOT EXISTS `user_files` (
    `file_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_name` VARCHAR(50) NOT NULL,
    `file_name` VARCHAR(255) NOT NULL,
    `file_path` VARCHAR(255) NOT NULL,
    `file_size` BIGINT,
    `file_type` VARCHAR(255),
    `upload_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户文件表';

-- ============================================================
-- 6. 校园活动
-- ============================================================

CREATE TABLE IF NOT EXISTS `campus_event` (
    `event_id` INT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `location` VARCHAR(200),
    `event_time` DATETIME NOT NULL,
    `organizer` VARCHAR(100),
    `max_participants` INT DEFAULT 0 COMMENT '0表示不限制',
    `current_participants` INT DEFAULT 0,
    `cover_image` VARCHAR(500),
    `user_name` VARCHAR(50) NOT NULL COMMENT '发布者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `status` VARCHAR(20) DEFAULT 'upcoming' COMMENT 'upcoming/ongoing/ended/cancelled',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园活动表';

CREATE TABLE IF NOT EXISTS `event_registration` (
    `registration_id` INT AUTO_INCREMENT PRIMARY KEY,
    `event_id` INT NOT NULL,
    `user_name` VARCHAR(50) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_event_user` (`event_id`, `user_name`),
    FOREIGN KEY (`event_id`) REFERENCES `campus_event`(`event_id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ============================================================
-- 7. 失物招领
-- ============================================================

CREATE TABLE IF NOT EXISTS `lost_found` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `description` TEXT,
    `location` VARCHAR(200),
    `type` ENUM('lost','found') NOT NULL,
    `image` VARCHAR(500),
    `contact_info` VARCHAR(200),
    `status` ENUM('open','closed') DEFAULT 'open',
    `user_name` VARCHAR(50) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_type` (`type`),
    INDEX `idx_status` (`status`),
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领表';

-- ============================================================
-- 8. 二手交易
-- ============================================================

CREATE TABLE IF NOT EXISTS `second_hand_product` (
    `product_id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_name` VARCHAR(50) NOT NULL COMMENT '卖家',
    `product_name` VARCHAR(200) NOT NULL,
    `product_description` TEXT,
    `product_condition` VARCHAR(20) COMMENT '几成新',
    `price` DECIMAL(10,2) NOT NULL,
    `original_price` DECIMAL(10,2),
    `product_images` TEXT COMMENT '图片URL，逗号分隔',
    `category` VARCHAR(50),
    `status` VARCHAR(20) DEFAULT 'on_sale' COMMENT 'on_sale/sold/reserved',
    `view_count` INT DEFAULT 0,
    `want_count` INT DEFAULT 0,
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_name` (`user_name`),
    INDEX `idx_status` (`status`),
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品表';

CREATE TABLE IF NOT EXISTS `product_order` (
    `order_id` INT AUTO_INCREMENT PRIMARY KEY,
    `order_no` VARCHAR(100) NOT NULL UNIQUE,
    `product_id` INT NOT NULL,
    `seller_name` VARCHAR(50) NOT NULL,
    `buyer_name` VARCHAR(50) NOT NULL,
    `product_name` VARCHAR(200) NOT NULL,
    `product_image` VARCHAR(500),
    `price` DECIMAL(10,2) NOT NULL,
    `status` VARCHAR(20) DEFAULT 'pending_payment' COMMENT 'pending_payment/paid/completed/cancelled',
    `payment_time` TIMESTAMP NULL,
    `complete_time` TIMESTAMP NULL,
    `cancel_reason` VARCHAR(500),
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_seller` (`seller_name`),
    INDEX `idx_buyer` (`buyer_name`),
    INDEX `idx_status` (`status`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 9. 校园资讯
-- ============================================================

CREATE TABLE IF NOT EXISTS `campus_news` (
    `news_id` INT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `summary` VARCHAR(500),
    `cover_image` VARCHAR(500),
    `author` VARCHAR(50),
    `category` VARCHAR(50) DEFAULT 'general' COMMENT 'general/academic/activity/notice',
    `is_published` TINYINT(1) DEFAULT 0,
    `view_count` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园资讯表';

-- ============================================================
-- 10. 初始数据
-- ============================================================

-- 管理员账户（密码：admin123）
INSERT IGNORE INTO `user` (`user_name`, `user_password`, `user_email`, `user_gender`, `role`, `user_bio`, `points`, `level`)
VALUES ('admin', '$2a$10$uV3866K.9vSt3e1.7ioFAOdAXbvXZ9S4eLgCBGTysjonH4/53XL1.', 'admin@example.com', '女', 'admin', '系统管理员，负责论坛日常维护', 120, 'silver')
ON DUPLICATE KEY UPDATE `user_password` = VALUES(`user_password`);

-- 超级管理员账户（密码：boss123）
INSERT IGNORE INTO `user` (`user_name`, `user_password`, `user_email`, `user_gender`, `role`, `user_bio`, `points`, `level`)
VALUES ('boss', '$2a$10$Hhkf8AYz6q2l5qLejt1OrOnJiSOU4mkQPC9REMSkiqiBc4lRHj6Wq', 'boss@example.com', '男', 'boss', '超级管理员，升达论坛创始人', 200, 'gold')
ON DUPLICATE KEY UPDATE `user_password` = VALUES(`user_password`);

-- 普通测试用户（密码均为 123456）
INSERT IGNORE INTO `user` (`user_name`, `user_password`, `user_email`, `user_gender`, `role`, `user_bio`, `points`, `level`) VALUES
('zhangsan', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'zhangsan@shengda.edu.cn', '男', 'user', '计算机科学与技术专业大三学生，热爱编程', 85, 'silver'),
('lisi', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'lisi@shengda.edu.cn', '女', 'user', '英语专业，喜欢阅读和写作', 42, 'bronze'),
('wangwu', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'wangwu@shengda.edu.cn', '男', 'user', '会计学专业，校园摄影爱好者', 156, 'gold'),
('zhaoliu', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'zhaoliu@shengda.edu.cn', '女', 'user', '艺术设计专业，兼职做校园二手交易', 68, 'silver'),
('sunqi', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'sunqi@shengda.edu.cn', '男', 'user', '软件工程专业，Vue3 + Spring Boot 全栈开发者', 230, 'gold'),
('zhouba', '$2a$10$LsPpUln0ItkvxH371Zkt/elNnoifeZRsrJp3.bIWk1f9A2e/iTObS', 'zhouba@shengda.edu.cn', '女', 'user', '市场营销专业，学生会文艺部部长', 55, 'silver')
ON DUPLICATE KEY UPDATE `user_password` = VALUES(`user_password`);

-- ============================================================
-- 帖子数据
-- ============================================================

INSERT INTO `tie` (`tie_title`, `tie_content`, `user_name`, `tie_type`, `is_pinned`, `is_featured`, `tie_create_time`)
SELECT * FROM (
  SELECT '期末复习资料分享', '整理了一学期的笔记，涵盖所有重点知识点，包括高数、线代、概率论三门课的核心公式和典型例题，希望能帮助到大家！', 'admin', 'academic', 1, 1, DATE_SUB(NOW(), INTERVAL 3 HOUR)
  UNION ALL SELECT '食堂新开了一家麻辣烫', '二食堂三楼新开的，味道还不错，推荐大家去尝尝，特别是他们家的牛肉丸和宽粉，价格也很实惠。', 'boss', 'life', 0, 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)
  UNION ALL SELECT 'Vue3 组合式 API 入门指南', '从零开始学习 Vue3 的组合式 API，适合新手，包含 setup、ref、reactive、computed 等核心概念的详细讲解。附带完整代码示例和项目实战。', 'sunqi', 'tech', 0, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)
  UNION ALL SELECT '二手教材出售', '大三大四的教材，基本全新，低价出售。包括：数据结构、算法设计与分析、操作系统等计算机专业教材。', 'zhaoliu', 'secondhand', 0, 0, DATE_SUB(NOW(), INTERVAL 2 DAY)
  UNION ALL SELECT '图书馆自习区推荐', '分享几个图书馆比较安静的自习位置，四楼东侧靠窗的位置采光好且安静，适合长期备考的同学。', 'lisi', 'life', 0, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)
  UNION ALL SELECT 'Spring Boot + MyBatis 项目实战', '手把手教你从零搭建一个 Spring Boot + MyBatis 的后端项目，涵盖分层架构、JWT 认证、统一异常处理等内容。', 'sunqi', 'tech', 0, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)
  UNION ALL SELECT '校园摄影大赛作品征集', '第九届校园摄影大赛开始征集作品啦！主题为"升达的四季"，投稿截止日期为本月底，丰厚奖品等你来拿。', 'wangwu', 'life', 0, 0, DATE_SUB(NOW(), INTERVAL 12 HOUR)
  UNION ALL SELECT '高数期末考试范围确认', '刚从老师那里确认了高数期末考试范围：第七章到第十一章，重点是多元函数微分和重积分，大家抓紧复习！', 'zhangsan', 'academic', 0, 0, DATE_SUB(NOW(), INTERVAL 2 HOUR)
  UNION ALL SELECT '求推荐好用的笔记软件', '最近想换一个笔记软件，之前用的有道笔记感觉同步太慢了，大家有什么推荐吗？Notion 和 Obsidian 哪个更适合学生党？', 'lisi', 'tech', 0, 0, DATE_SUB(NOW(), INTERVAL 8 HOUR)
  UNION ALL SELECT '校园歌手大赛报名开始了', '一年一度的校园歌手大赛开始报名！初赛在大礼堂举行，欢迎所有热爱音乐的同学积极参与。', 'zhouba', 'life', 0, 0, DATE_SUB(NOW(), INTERVAL 4 HOUR)
  UNION ALL SELECT '匿名树洞：你最近最烦心的事', '这里是匿名树洞，大家可以说说最近烦心的事情，不用有压力，互相倾诉互相鼓励。', 'admin', 'life', 0, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)
  UNION ALL SELECT '计算机二级备考经验分享', '刚通过了计算机二级 Python 科目，分享一下备考经验：刷题是关键，推荐使用未来教育的题库，每天坚持做两套模拟题。', 'zhangsan', 'academic', 0, 0, DATE_SUB(NOW(), INTERVAL 5 DAY)
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `tie` LIMIT 1);

-- ============================================================
-- 树洞数据
-- ============================================================

INSERT INTO `tree_hole` (`id`, `content`, `user_name`, `create_time`, `like_count`, `view_count`)
SELECT * FROM (
  SELECT 1, '最近期末压力好大，感觉时间完全不够用...每天都熬夜到两三点，第二天上课又困。', 'lisi', DATE_SUB(NOW(), INTERVAL 20 HOUR), 5, 120
  UNION ALL SELECT 2, '喜欢上了一个人，但是不敢表白，怕连朋友都做不成。每天偷偷看TA的朋友圈，感觉自己好怂。', 'zhangsan', DATE_SUB(NOW(), INTERVAL 2 DAY), 12, 350
  UNION ALL SELECT 3, '宿舍关系真的好难处理，室友每天晚上打游戏到很晚，说了好几次也没用。想换宿舍又怕闹僵。', 'wangwu', DATE_SUB(NOW(), INTERVAL 3 DAY), 8, 280
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `tree_hole` LIMIT 1);

INSERT INTO `tree_hole_reply` (`reply_id`, `content`, `user_name`, `tree_hole_id`, `parent_reply_id`, `create_time`)
SELECT * FROM (
  SELECT 1, '加油！合理安排时间，适当运动放松，你可以的！', 'admin', 1, NULL, DATE_SUB(NOW(), INTERVAL 15 HOUR)
  UNION ALL SELECT 2, '同感，每天都在赶 deadline，希望假期快点来。', 'zhaoliu', 1, NULL, DATE_SUB(NOW(), INTERVAL 10 HOUR)
  UNION ALL SELECT 3, '冲就完事了，不说永远不知道结果！', 'sunqi', 2, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)
  UNION ALL SELECT 4, '建议和室友好好谈一次，定个熄灯后的规矩。', 'admin', 3, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY)
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `tree_hole_reply` LIMIT 1);

-- ============================================================
-- 回复数据
-- ============================================================

INSERT INTO `reply` (`reply_content`, `user_name`, `tie_id`, `reply_create_time`)
SELECT * FROM (
  SELECT '太感谢了！正好高数复习没头绪，这份笔记来得太及时了！', 'zhangsan', 1, DATE_SUB(NOW(), INTERVAL 2 HOUR)
  UNION ALL SELECT '请问线代部分有没有往年真题？', 'lisi', 1, DATE_SUB(NOW(), INTERVAL 1 HOUR)
  UNION ALL SELECT '我也去尝了，确实不错，推荐加一份午餐肉！', 'admin', 2, DATE_SUB(NOW(), INTERVAL 4 HOUR)
  UNION ALL SELECT '写得很详细，已收藏！请问有配套的 GitHub 仓库吗？', 'zhangsan', 3, DATE_SUB(NOW(), INTERVAL 20 HOUR)
  UNION ALL SELECT '有的，文章末尾有链接，欢迎 star！', 'sunqi', 3, DATE_SUB(NOW(), INTERVAL 18 HOUR)
  UNION ALL SELECT '四楼东侧确实不错，但是插座太少了，建议带个充电宝。', 'wangwu', 5, DATE_SUB(NOW(), INTERVAL 5 HOUR)
  UNION ALL SELECT '数据结构那本卖多少钱？', 'sunqi', 4, DATE_SUB(NOW(), INTERVAL 1 DAY)
  UNION ALL SELECT '30 元出，可以小刀，私信我聊~', 'zhaoliu', 4, DATE_SUB(NOW(), INTERVAL 12 HOUR)
  UNION ALL SELECT '老师说的重点和书上例题重合度高吗？', 'lisi', 8, DATE_SUB(NOW(), INTERVAL 1 HOUR)
  UNION ALL SELECT '推荐 Obsidian！本地存储不用担心同步问题，而且插件生态很强大。', 'sunqi', 9, DATE_SUB(NOW(), INTERVAL 6 HOUR)
  UNION ALL SELECT 'Notion 也挺好的，协作功能更强，小组作业用它很方便。', 'zhouba', 9, DATE_SUB(NOW(), INTERVAL 5 HOUR)
  UNION ALL SELECT '报名了！准备唱一首《晴天》，大家来捧场啊~', 'zhangsan', 10, DATE_SUB(NOW(), INTERVAL 3 HOUR)
  UNION ALL SELECT '最近期末压力好大，感觉时间完全不够用...', 'lisi', 11, DATE_SUB(NOW(), INTERVAL 20 HOUR)
  UNION ALL SELECT '加油！合理安排时间，适当运动放松，你可以的！', 'admin', 11, DATE_SUB(NOW(), INTERVAL 15 HOUR)
  UNION ALL SELECT '同感，每天都在赶 deadline，希望假期快点来。', 'zhaoliu', 11, DATE_SUB(NOW(), INTERVAL 10 HOUR)
  UNION ALL SELECT '经验很有用，我下学期也打算考，感谢分享！', 'wangwu', 12, DATE_SUB(NOW(), INTERVAL 4 DAY)
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `reply` LIMIT 1);

-- ============================================================
-- 帖子点赞数据
-- ============================================================

INSERT IGNORE INTO `post_like` (`tie_id`, `user_name`) VALUES
(1, 'zhangsan'), (1, 'lisi'), (1, 'wangwu'), (1, 'zhaoliu'), (1, 'sunqi'),
(2, 'admin'), (2, 'zhangsan'), (2, 'zhouba'),
(3, 'zhangsan'), (3, 'lisi'), (3, 'admin'), (3, 'wangwu'),
(4, 'sunqi'), (4, 'lisi'),
(5, 'zhangsan'), (5, 'admin'), (5, 'zhaoliu'),
(6, 'zhangsan'), (6, 'wangwu'), (6, 'admin'),
(7, 'lisi'), (7, 'zhangsan'), (7, 'admin'), (7, 'zhaoliu'), (7, 'sunqi'), (7, 'zhouba'),
(8, 'admin'), (8, 'wangwu'),
(10, 'zhangsan'), (10, 'admin'), (10, 'lisi'),
(11, 'zhangsan'), (11, 'wangwu'), (11, 'zhaoliu'), (11, 'sunqi'), (11, 'zhouba'),
(12, 'admin'), (12, 'lisi');

-- ============================================================
-- 帖子收藏数据
-- ============================================================

INSERT IGNORE INTO `post_favorite` (`tie_id`, `user_name`) VALUES
(1, 'zhangsan'), (1, 'lisi'), (1, 'wangwu'),
(3, 'zhangsan'), (3, 'wangwu'), (3, 'admin'),
(5, 'zhangsan'), (5, 'zhaoliu'),
(6, 'zhangsan'), (6, 'lisi'),
(7, 'admin'), (7, 'lisi'), (7, 'zhangsan'),
(8, 'lisi'), (8, 'zhangsan'),
(12, 'wangwu'), (12, 'zhangsan');

-- ============================================================
-- 回复点赞数据
-- ============================================================

INSERT IGNORE INTO `reply_like` (`reply_id`, `user_name`) VALUES
(1, 'admin'), (1, 'lisi'), (1, 'wangwu'),
(3, 'boss'), (3, 'zhangsan'),
(4, 'sunqi'), (4, 'admin'),
(5, 'zhangsan'), (5, 'admin'),
(6, 'lisi'), (6, 'admin'),
(10, 'lisi'), (10, 'zhangsan'),
(10, 'wangwu'),
(11, 'lisi'),
(13, 'admin'), (13, 'zhaoliu'), (13, 'zhouba'),
(14, 'lisi'), (14, 'zhaoliu');

-- ============================================================
-- 通知数据
-- ============================================================

INSERT INTO `notification` (`user_name`, `type`, `title`, `content`, `related_id`, `is_read`)
SELECT * FROM (
  SELECT 'admin', 'reply', '新回复', 'zhangsan 回复了你的帖子「期末复习资料分享」', 1, 1
  UNION ALL SELECT 'admin', 'reply', '新回复', 'lisi 回复了你的帖子「期末复习资料分享」', 1, 0
  UNION ALL SELECT 'admin', 'like', '被点赞', 'zhangsan 点赞了你的帖子「期末复习资料分享」', 1, 1
  UNION ALL SELECT 'boss', 'like', '被点赞', 'admin 点赞了你的帖子「食堂新开了一家麻辣烫」', 2, 0
  UNION ALL SELECT 'sunqi', 'reply', '新回复', 'zhangsan 回复了你的帖子「Vue3 组合式 API 入门指南」', 3, 1
  UNION ALL SELECT 'sunqi', 'reply', '新回复', 'admin 回复了你的帖子「Vue3 组合式 API 入门指南」', 3, 0
  UNION ALL SELECT 'sunqi', 'like', '被点赞', 'lisi 点赞了你的帖子「Vue3 组合式 API 入门指南」', 3, 0
  UNION ALL SELECT 'zhangsan', 'reply', '新回复', 'sunqi 回复了你的帖子「高数期末考试范围确认」', 8, 0
  UNION ALL SELECT 'zhangsan', 'system', '系统通知', '恭喜你获得「活跃用户」称号！连续发帖 5 天，奖励 20 积分。', NULL, 0
  UNION ALL SELECT 'lisi', 'reply', '新回复', 'admin 回复了你在「匿名树洞」中的留言', 11, 0
  UNION ALL SELECT 'zhouba', 'like', '被点赞', 'zhangsan 点赞了你的帖子「校园歌手大赛报名开始了」', 10, 0
  UNION ALL SELECT 'zhaoliu', 'reply', '新回复', 'sunqi 回复了你的帖子「二手教材出售」', 4, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `notification` LIMIT 1);

-- ============================================================
-- 标签数据
-- ============================================================

INSERT IGNORE INTO `tag` (`tag_name`, `post_count`) VALUES
('期末复习', 3),
('高数', 2),
('Vue3', 1),
('Spring Boot', 2),
('二手交易', 2),
('校园生活', 4),
('摄影', 1),
('Python', 1),
('笔记软件', 1),
('编程', 3),
('备考', 2),
('活动', 2);

-- ============================================================
-- 帖子标签关联数据
-- ============================================================

INSERT IGNORE INTO `post_tag` (`tie_id`, `tag_id`) VALUES
(1, 1), (1, 2), (1, 11),
(2, 6),
(3, 3), (3, 10),
(4, 5),
(5, 6),
(6, 4), (6, 10),
(7, 7), (7, 12),
(8, 1), (8, 2), (8, 11),
(9, 9),
(10, 12),
(12, 8), (12, 11);

-- ============================================================
-- @提及数据
-- ============================================================

INSERT INTO `post_mention` (`tie_id`, `reply_id`, `mentioned_user`, `is_read`)
SELECT * FROM (
  SELECT 3, 4, 'sunqi', 1
  UNION ALL SELECT 4, 8, 'zhaoliu', 1
  UNION ALL SELECT 1, NULL, 'zhangsan', 1
  UNION ALL SELECT 10, 12, 'zhouba', 0
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `post_mention` LIMIT 1);

-- ============================================================
-- 私信数据
-- ============================================================

INSERT INTO `private_message` (`sender_name`, `receiver_name`, `message_content`, `message_type`, `is_read`, `send_time`)
SELECT * FROM (
  SELECT 'sunqi', 'zhangsan', '你好，看到你在帖子下面问 GitHub 仓库，地址是 github.com/sunqi/vue3-demo', 'text', 1, DATE_SUB(NOW(), INTERVAL 19 HOUR)
  UNION ALL SELECT 'zhangsan', 'sunqi', '收到，已经 star 了，感谢分享！', 'text', 1, DATE_SUB(NOW(), INTERVAL 18 HOUR)
  UNION ALL SELECT 'sunqi', 'zhangsan', '不客气，有问题随时问我~', 'text', 0, DATE_SUB(NOW(), INTERVAL 17 HOUR)
  UNION ALL SELECT 'sunqi', 'zhaoliu', '数据结构那本还在吗？30 元可以接受', 'text', 1, DATE_SUB(NOW(), INTERVAL 22 HOUR)
  UNION ALL SELECT 'zhaoliu', 'sunqi', '还在的，你什么时候方便拿？', 'text', 1, DATE_SUB(NOW(), INTERVAL 20 HOUR)
  UNION ALL SELECT 'sunqi', 'zhaoliu', '明天下午图书馆门口见？', 'text', 1, DATE_SUB(NOW(), INTERVAL 18 HOUR)
  UNION ALL SELECT 'zhaoliu', 'sunqi', '好的，下午三点可以吗？', 'text', 0, DATE_SUB(NOW(), INTERVAL 16 HOUR)
  UNION ALL SELECT 'lisi', 'admin', '管理员你好，我想请问一下怎么修改个人资料？', 'text', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)
  UNION ALL SELECT 'admin', 'lisi', '你好！点击右上角头像进入个人中心，就可以编辑个人资料了。', 'text', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)
  UNION ALL SELECT 'lisi', 'admin', '找到了，谢谢！', 'text', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)
  UNION ALL SELECT 'zhouba', 'wangwu', '你好，校园摄影大赛的海报可以帮忙设计一下吗？', 'text', 0, DATE_SUB(NOW(), INTERVAL 10 HOUR)
  UNION ALL SELECT 'zhangsan', 'lisi', '你那个笔记软件最后选了哪个？', 'text', 0, DATE_SUB(NOW(), INTERVAL 3 HOUR)
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `private_message` LIMIT 1);

-- ============================================================
-- 校园活动数据（仅在表为空时插入，避免重复）
-- ============================================================

INSERT INTO `campus_event` (`title`, `content`, `location`, `event_time`, `organizer`, `max_participants`, `current_participants`, `user_name`, `status`)
SELECT * FROM (
  SELECT '2026 年春季校园招聘会', '本次招聘会共有 50 余家知名企业参加，涵盖 IT、金融、教育等多个行业。请携带个人简历，着正装出席。现场设有简历诊断区和面试指导区。', '体育馆一楼', DATE_ADD(NOW(), INTERVAL 7 DAY), '就业指导中心', 500, 128, 'boss', 'upcoming'
  UNION ALL SELECT 'Python 编程马拉松', '为期两天的编程马拉松活动！主题为"用代码改变校园"，组队参赛，每队 3-5 人。提供免费咖啡和零食，获奖队伍有丰厚奖金。', '信息工程学院实验楼', DATE_ADD(NOW(), INTERVAL 14 DAY), '计算机协会', 80, 45, 'sunqi', 'upcoming'
  UNION ALL SELECT '校园读书分享会', '本期分享书目：《人类简史》。欢迎对历史、哲学、社会学感兴趣的同学参加，现场有免费茶点，参与即可获得图书馆借阅额度加成。', '图书馆三楼报告厅', DATE_ADD(NOW(), INTERVAL 3 DAY), '读书协会', 60, 38, 'lisi', 'upcoming'
  UNION ALL SELECT '升达好声音决赛', '经过三轮海选，十位选手脱颖而出进入决赛！来现场为你喜欢的选手投票，门票免费领取。', '大礼堂', DATE_ADD(NOW(), INTERVAL 5 DAY), '学生会文艺部', 300, 267, 'zhouba', 'upcoming'
  UNION ALL SELECT '毕业生座谈会', '邀请优秀校友回校分享求职和创业经验，涵盖简历制作、面试技巧、职业规划等话题。大三大四同学不要错过！', '行政楼会议室', DATE_SUB(NOW(), INTERVAL 2 DAY), '校友会', 100, 95, 'admin', 'ended'
  UNION ALL SELECT '周末骑行活动', '环龙湖骑行，全程约 30 公里，适合入门级骑行爱好者。自带自行车，学校门口集合出发，预计 3 小时完成。', '学校南门', DATE_ADD(NOW(), INTERVAL 10 DAY), '骑行社', 30, 12, 'wangwu', 'upcoming'
  UNION ALL SELECT '冬至包饺子活动', '一年一度的冬至包饺子活动来啦！所有材料由学校食堂提供，一起感受传统节日氛围。', '二食堂一楼', DATE_ADD(NOW(), INTERVAL 20 DAY), '后勤服务中心', 200, 56, 'admin', 'upcoming'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `campus_event` LIMIT 1);

-- ============================================================
-- 活动报名数据
-- ============================================================

INSERT INTO `event_registration` (`event_id`, `user_name`)
SELECT * FROM (
  SELECT 1, 'zhangsan' UNION ALL SELECT 1, 'lisi' UNION ALL SELECT 1, 'wangwu' UNION ALL SELECT 1, 'zhaoliu' UNION ALL SELECT 1, 'sunqi'
  UNION ALL SELECT 2, 'zhangsan' UNION ALL SELECT 2, 'sunqi' UNION ALL SELECT 2, 'wangwu'
  UNION ALL SELECT 3, 'zhangsan' UNION ALL SELECT 3, 'lisi' UNION ALL SELECT 3, 'admin'
  UNION ALL SELECT 4, 'zhangsan' UNION ALL SELECT 4, 'lisi' UNION ALL SELECT 4, 'admin' UNION ALL SELECT 4, 'wangwu' UNION ALL SELECT 4, 'zhaoliu' UNION ALL SELECT 4, 'sunqi'
  UNION ALL SELECT 5, 'zhangsan' UNION ALL SELECT 5, 'lisi' UNION ALL SELECT 5, 'wangwu' UNION ALL SELECT 5, 'zhaoliu' UNION ALL SELECT 5, 'sunqi' UNION ALL SELECT 5, 'zhouba'
  UNION ALL SELECT 6, 'wangwu' UNION ALL SELECT 6, 'admin'
  UNION ALL SELECT 7, 'admin' UNION ALL SELECT 7, 'zhangsan' UNION ALL SELECT 7, 'lisi' UNION ALL SELECT 7, 'zhouba'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `event_registration` LIMIT 1);

-- ============================================================
-- 失物招领数据
-- ============================================================

INSERT INTO `lost_found` (`title`, `description`, `location`, `type`, `contact_info`, `status`, `user_name`)
SELECT * FROM (
  SELECT '丢失黑色钱包', '昨天下午在图书馆三楼丢失一个黑色皮质钱包，内有学生证和校园卡，姓名张三。捡到的同学请联系我，必有重谢！', '图书馆三楼阅览室', 'lost', '微信：zhangsan_2026', 'open', 'zhangsan'
  UNION ALL SELECT '捡到一把雨伞', '今天中午在二食堂门口捡到一把蓝色折叠伞，伞柄上有个小挂件。请失主到二食堂一楼服务台认领。', '二食堂门口', 'found', '二食堂服务台', 'open', 'admin'
  UNION ALL SELECT '丢失 AirPods 耳机', '周三晚上在操场跑步时掉了一只 AirPods Pro 右耳，白色，壳上有贴纸。如果有人捡到请联系我，非常感谢！', '操场跑道', 'lost', 'QQ：123456789', 'open', 'wangwu'
  UNION ALL SELECT '捡到一本《数据结构》教材', '在教学楼 B 栋 302 教室捡到一本《数据结构（C语言版）》，书上有笔记和名字但看不太清。', '教学楼 B 栋 302', 'found', '教学楼 B 栋门卫处', 'closed', 'lisi'
  UNION ALL SELECT '丢失校园卡', '校园卡丢了，卡号 20230101XX，姓名李四。今天上午在去食堂路上发现丢失，请好心人联系我。', '一食堂到教学楼路上', 'lost', '电话：138XXXX5678', 'open', 'lisi'
  UNION ALL SELECT '捡到一串钥匙', '在宿舍楼 5 号楼一楼大厅捡到一串钥匙，共三把，还有一个小黄鸭钥匙扣。', '5 号宿舍楼一楼', 'found', '5 号楼宿管阿姨处', 'open', 'zhaoliu'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `lost_found` LIMIT 1);

-- ============================================================
-- 二手商品数据
-- ============================================================

INSERT INTO `second_hand_product` (`user_name`, `product_name`, `product_description`, `product_condition`, `price`, `original_price`, `category`, `status`, `view_count`, `want_count`)
SELECT * FROM (
  SELECT 'zhaoliu', '数据结构教材（C语言版）', '严蔚敏版，大二上课用的，基本没怎么写，有少量铅笔标注可以擦除。附带课后习题答案册。', '9成新', 25.00, 59.00, '教材', 'on_sale', 48, 8
  UNION ALL SELECT 'zhaoliu', '罗技 G304 无线鼠标', '用了半年左右，手感很好，送鼠标垫。因为换了新的所以出。', '8成新', 120.00, 199.00, '数码', 'on_sale', 86, 15
  UNION ALL SELECT 'wangwu', '佳能 EOS M50 微单相机', '带 15-45mm 套机镜头，快门次数不到 5000，成色很新。送相机包和 64G 存储卡。', '95新', 2800.00, 4299.00, '数码', 'on_sale', 234, 32
  UNION ALL SELECT 'sunqi', '机械键盘（红轴）', 'IKBC C87，红轴，PBT 键帽，手感不错。用了一年左右，功能完好。', '8成新', 150.00, 299.00, '数码', 'on_sale', 67, 10
  UNION ALL SELECT 'zhangsan', '考研数学复习全书', '李永乐版，2025 版，写了一部分笔记，大部分空白。适合 26 考研的同学。', '8成新', 30.00, 68.00, '教材', 'on_sale', 55, 12
  UNION ALL SELECT 'zhangsan', '小米台灯 Pro', '用了两个月，护眼效果很好，三档调光。因为搬宿舍不方便带走所以出。', '95新', 80.00, 169.00, '生活', 'on_sale', 42, 6
  UNION ALL SELECT 'lisi', '英语四级真题集', '包含近十年真题及详解，星火英语版，写了一套其余全新。', '9成新', 18.00, 45.00, '教材', 'on_sale', 38, 5
  UNION ALL SELECT 'wangwu', '索尼 WH-1000XM4 头戴式耳机', '降噪效果极佳，适合图书馆学习。有轻微使用痕迹，功能完好。', '85新', 1200.00, 2699.00, '数码', 'sold', 312, 45
  UNION ALL SELECT 'zhaoliu', '瑜伽垫（加厚 10mm）', '买来只用了几次，粉色，带收纳袋。', '95新', 35.00, 79.00, '运动', 'on_sale', 28, 3
  UNION ALL SELECT 'sunqi', '《深入理解计算机系统》（CSAPP）', '经典 CS 书籍，第三版中文翻译。有少量标注，整体很新。', '9成新', 50.00, 139.00, '教材', 'reserved', 91, 18
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `second_hand_product` LIMIT 1);

-- ============================================================
-- 订单数据
-- ============================================================

INSERT INTO `product_order` (`order_no`, `product_id`, `seller_name`, `buyer_name`, `product_name`, `price`, `status`, `create_time`)
SELECT * FROM (
  SELECT 'ORD20260501001', 8, 'wangwu', 'sunqi', '索尼 WH-1000XM4 头戴式耳机', 1200.00, 'completed', DATE_SUB(NOW(), INTERVAL 5 DAY)
  UNION ALL SELECT 'ORD20260508001', 10, 'sunqi', 'zhangsan', '《深入理解计算机系统》（CSAPP）', 50.00, 'pending_payment', DATE_SUB(NOW(), INTERVAL 2 HOUR)
  UNION ALL SELECT 'ORD20260507001', 2, 'zhaoliu', 'lisi', '罗技 G304 无线鼠标', 120.00, 'paid', DATE_SUB(NOW(), INTERVAL 1 DAY)
  UNION ALL SELECT 'ORD20260505001', 1, 'zhaoliu', 'wangwu', '数据结构教材（C语言版）', 25.00, 'completed', DATE_SUB(NOW(), INTERVAL 3 DAY)
  UNION ALL SELECT 'ORD20260503001', 5, 'zhangsan', 'lisi', '考研数学复习全书', 30.00, 'cancelled', DATE_SUB(NOW(), INTERVAL 6 DAY)
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `product_order` LIMIT 1);

-- ============================================================
-- 校园资讯数据
-- ============================================================

INSERT INTO `campus_news` (`title`, `content`, `summary`, `author`, `category`, `is_published`, `view_count`)
SELECT * FROM (
  SELECT '2026 年春季学期校历发布', '根据学校安排，2026 年春季学期于 2 月 24 日正式上课，7 月 4 日放假。考试周为 6 月 23 日至 7 月 3 日。请同学们合理安排学习计划，注意各科考试时间。暑假期间学校图书馆和食堂照常开放，具体时间另行通知。', '2026 春季学期校历已发布，2月24日开学，7月4日放假。', '教务处', 'academic', 1, 1256
  UNION ALL SELECT '学校新建智能图书馆正式启用', '经过一年的建设，我校新智能图书馆于今日正式启用。新图书馆总面积 12000 平方米，设有 2000 个阅览座位、24 小时自习室、多媒体阅览区和创客空间。所有座位支持线上预约，借还书实现全自动化。', '新智能图书馆启用，面积12000㎡，2000座位，支持线上预约。', '图书馆', 'notice', 1, 2340
  UNION ALL SELECT '校园歌手大赛决赛名单公布', '经过三轮海选，共有 10 位选手进入校园歌手大赛决赛。决赛将于本周六晚 7 点在大礼堂举行，届时将评选出冠亚季军及最佳人气奖。', '校园歌手大赛决赛名单出炉，本周六晚7点大礼堂见！', '学生会', 'activity', 1, 876
  UNION ALL SELECT '计算机等级考试报名通知', '全国计算机等级考试（NCRE）2026 年上半年考试报名已开始，报名截止日期为 3 月 15 日。考试时间为 3 月 29 日至 31 日。请有意报考的同学登录中国教育考试网进行网上报名。', 'NCRE 上半年报名已开始，截止3月15日，考试3月29-31日。', '教务处', 'notice', 1, 654
  UNION ALL SELECT '校运动会圆满落幕', '为期三天的第十八届校运动会于昨日圆满落幕。本次运动会共有 1200 余名运动员参赛，打破了 5 项校纪录。信息工程学院获得团体总分第一名，商学院和外国语学院分获二三名。', '第十八届校运动会落幕，信工学院获团体冠军，破5项校纪录。', '体育部', 'activity', 1, 1543
  UNION ALL SELECT '关于 2026 年暑假社会实践活动的通知', '2026 年暑假社会实践活动现已开始报名。本次实践分为乡村振兴、社区服务、企业实习三个方向。参与社会实践可获得第二课堂学分，表现优秀者可参评社会实践优秀个人。', '暑假社会实践报名开始，三个方向可选，可获第二课堂学分。', '团委', 'notice', 1, 432
  UNION ALL SELECT '学校食堂新增夜宵窗口', '为满足同学们的需求，即日起一食堂和二食堂均增设夜宵窗口，营业时间延长至晚上 10 点。夜宵提供小馄饨、煎饼、烧烤等品类。', '食堂新增夜宵窗口，营业至晚10点，品类丰富。', '后勤处', 'general', 1, 2187
  UNION ALL SELECT '图书馆期末延长开放时间通知', '为方便同学们期末复习，6 月 10 日至 7 月 3 日期间，图书馆开放时间延长至晚上 11 点，24 小时自习室照常开放。请同学们注意休息，劳逸结合。', '图书馆期末延长开放至晚11点，6月10日-7月3日。', '图书馆', 'notice', 0, 0
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `campus_news` LIMIT 1);

