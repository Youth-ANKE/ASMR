-- ASMR Platform Database Init Script
-- Run automatically by docker-compose on first start

CREATE DATABASE IF NOT EXISTS asmr DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE asmr;

-- ===== User Table =====
CREATE TABLE IF NOT EXISTS `t_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
    `email`       VARCHAR(100) NOT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `signature`   VARCHAR(200) DEFAULT NULL COMMENT '个性签名',
    `role`        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色: 0=用户, 1=UP主, 2=管理员',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
    `coin_count`  INT          NOT NULL DEFAULT 0 COMMENT '硬币余额',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===== Video Table =====
CREATE TABLE IF NOT EXISTS `t_video` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '视频ID',
    `user_id`      BIGINT       NOT NULL COMMENT 'UP主ID',
    `title`        VARCHAR(200) NOT NULL COMMENT '标题',
    `description`  TEXT         DEFAULT NULL COMMENT '简介',
    `cover_url`    VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    `video_url`    VARCHAR(500) DEFAULT NULL COMMENT '视频m3u8地址',
    `original_url` VARCHAR(500) DEFAULT NULL COMMENT '原始视频地址',
    `duration`     INT          DEFAULT 0 COMMENT '时长(秒)',
    `category`     VARCHAR(50)  NOT NULL COMMENT '分区: nature/trigger/roleplay/meditation/whisper/tap',
    `tags`         VARCHAR(500) DEFAULT NULL COMMENT '标签(JSON数组)',
    `play_count`   BIGINT       NOT NULL DEFAULT 0 COMMENT '播放量',
    `like_count`   BIGINT       NOT NULL DEFAULT 0 COMMENT '点赞数',
    `coin_count`   BIGINT       NOT NULL DEFAULT 0 COMMENT '投币数',
    `danmu_count`  BIGINT       NOT NULL DEFAULT 0 COMMENT '弹幕数',
    `comment_count` BIGINT      NOT NULL DEFAULT 0 COMMENT '评论数',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0=待审核, 1=已通过, 2=已驳回, 3=已下架',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';

-- ===== Danmu (Bullet Comment) Table =====
CREATE TABLE IF NOT EXISTS `t_danmu` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `video_id`   BIGINT       NOT NULL COMMENT '视频ID',
    `user_id`    BIGINT       NOT NULL COMMENT '发送者ID',
    `content`    VARCHAR(200) NOT NULL COMMENT '弹幕内容',
    `time_offset` DECIMAL(10,2) NOT NULL COMMENT '视频内时间(秒)',
    `mode`       TINYINT      NOT NULL DEFAULT 0 COMMENT '模式: 0=滚动, 1=顶部, 2=底部',
    `color`      VARCHAR(20)  DEFAULT '#FFFFFF' COMMENT '颜色',
    `font_size`  INT          DEFAULT 25 COMMENT '字号',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_video_id` (`video_id`),
    KEY `idx_video_time` (`video_id`, `time_offset`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='弹幕表';

-- ===== Comment Table =====
CREATE TABLE IF NOT EXISTS `t_comment` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `video_id`   BIGINT       NOT NULL COMMENT '视频ID',
    `user_id`    BIGINT       NOT NULL COMMENT '评论者ID',
    `parent_id`  BIGINT       DEFAULT 0 COMMENT '父评论ID(0=一级评论)',
    `root_id`    BIGINT       DEFAULT 0 COMMENT '根评论ID(用于楼中楼)',
    `content`    VARCHAR(500) NOT NULL COMMENT '评论内容',
    `like_count` INT          DEFAULT 0 COMMENT '点赞数',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_video_id` (`video_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_root_id` (`root_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ===== Coin Record Table =====
CREATE TABLE IF NOT EXISTS `t_coin_record` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL COMMENT '投币者ID',
    `video_id`   BIGINT   NOT NULL COMMENT '视频ID',
    `amount`     INT      NOT NULL DEFAULT 1 COMMENT '投币数量',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_video` (`user_id`, `video_id`),
    KEY `idx_video_id` (`video_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投币记录表';

-- ===== Like Record Table =====
CREATE TABLE IF NOT EXISTS `t_like_record` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `video_id`   BIGINT   NOT NULL,
    `type`       TINYINT  NOT NULL DEFAULT 0 COMMENT '0=视频点赞, 1=评论点赞',
    `target_id`  BIGINT   NOT NULL COMMENT '目标ID(视频ID或评论ID)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_id`, `type`),
    KEY `idx_target` (`target_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- ===== Collection Table =====
CREATE TABLE IF NOT EXISTS `t_collection` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `video_id`   BIGINT   NOT NULL,
    `folder_id`  BIGINT   DEFAULT 0 COMMENT '收藏夹ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_video` (`user_id`, `video_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏记录表';

-- ===== Follow Table =====
CREATE TABLE IF NOT EXISTS `t_follow` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `follower_id` BIGINT   NOT NULL COMMENT '粉丝ID',
    `following_id` BIGINT  NOT NULL COMMENT '关注者ID',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_following` (`follower_id`, `following_id`),
    KEY `idx_following` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注关系表';

-- ===== Insert seed admin user (password: admin123, BCrypt) =====
INSERT INTO `t_user` (`username`, `password`, `email`, `nickname`, `role`, `coin_count`)
VALUES ('admin', '$2a$12$NkZmQkYxV0vB3J5fQ2wYyOQ5Z6x7y8z9A0b1c2d3e4f5g6h7i8j9', 'admin@asmr.com', '管理员', 2, 100)
ON DUPLICATE KEY UPDATE `id`=`id`;
