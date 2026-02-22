-- 评论提醒表
CREATE TABLE `campus_comment_remind` (
  `remind_id` bigint NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `sender_name` varchar(50) NOT NULL COMMENT '发送者姓名',
  `sender_avatar` varchar(255) DEFAULT NULL COMMENT '发送者头像',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `comment_id` bigint NOT NULL COMMENT '评论ID',
  `parent_comment_id` bigint DEFAULT NULL COMMENT '父评论ID',
  `content_id` bigint NOT NULL COMMENT '原帖ID',
  `content` varchar(500) NOT NULL COMMENT '提醒内容',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读：0-未读，1-已读',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-正常 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`remind_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_comment_id` (`comment_id`),
  KEY `idx_content_id` (`content_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论提醒表';

-- 插入初始数据（可选）
-- INSERT INTO `campus_comment_remind` VALUES (1, 1001, '测试用户', NULL, 1002, 2001, 2000, 3001, '这是一条测试评论提醒', '/post/3001', 0, 0, NOW(), NOW());