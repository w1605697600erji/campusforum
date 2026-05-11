-- ============================================================
-- 迁移脚本 v2：匿名帖（树洞）独立分表
-- 执行方式：mysql -u root -p shengda < sql/migration_v2_tree_hole.sql
-- ============================================================

-- 1. 创建树洞帖子表
CREATE TABLE IF NOT EXISTS `tree_hole` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '树洞ID',
    `content` TEXT NOT NULL COMMENT '树洞内容',
    `user_name` VARCHAR(50) NOT NULL COMMENT '发布用户',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `view_count` INT DEFAULT 0 COMMENT '浏览数',
    FOREIGN KEY (`user_name`) REFERENCES `user`(`user_name`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='树洞匿名帖';

-- 2. 创建树洞回复表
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

-- 3. 迁移现有树洞帖子到新表
INSERT IGNORE INTO `tree_hole` (`id`, `content`, `user_name`, `create_time`, `like_count`, `view_count`)
SELECT
    t.tie_id,
    t.tie_content,
    t.user_name,
    t.tie_create_time,
    COALESCE(l.like_count, 0),
    COALESCE(v.view_count, 0)
FROM `tie` t
LEFT JOIN (
    SELECT tie_id, COUNT(*) AS like_count FROM post_like GROUP BY tie_id
) l ON t.tie_id = l.tie_id
LEFT JOIN (
    SELECT tie_id, COUNT(*) AS view_count FROM post_view GROUP BY tie_id
) v ON t.tie_id = v.tie_id
WHERE t.tie_type = 'treehole' OR t.is_anonymous = 1;

-- 4. 迁移现有树洞回复
INSERT IGNORE INTO `tree_hole_reply` (`reply_id`, `content`, `user_name`, `tree_hole_id`, `parent_reply_id`, `like_count`, `create_time`)
SELECT
    r.reply_id,
    r.reply_content,
    r.user_name,
    r.tie_id,
    r.parent_reply_id,
    COALESCE(rl.like_count, 0),
    r.reply_create_time
FROM `reply` r
LEFT JOIN (
    SELECT reply_id, COUNT(*) AS like_count FROM reply_like GROUP BY reply_id
) rl ON r.reply_id = rl.reply_id
WHERE r.tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);

-- 5. 从原表删除已迁移的树洞相关数据
-- 先删树洞帖子的关联数据
DELETE FROM `post_like` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `post_view` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `post_favorite` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `post_tag` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `post_mention` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `reply` WHERE tie_id IN (SELECT tie_id FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1);
DELETE FROM `tie` WHERE tie_type = 'treehole' OR is_anonymous = 1;
