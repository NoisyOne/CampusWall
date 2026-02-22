-- ----------------------------
-- Table structure for campus_eye_remind
-- 插眼提醒表
-- ----------------------------
DROP TABLE IF EXISTS `campus_eye_remind`;
CREATE TABLE `campus_eye_remind` (
  `remind_id` bigint NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `sender_name` varchar(50) NOT NULL COMMENT '发送者姓名',
  `sender_avatar` varchar(255) DEFAULT NULL COMMENT '发送者头像',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `target_type` tinyint NOT NULL COMMENT '目标类型：1-帖子 2-评论',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `content` varchar(500) NOT NULL COMMENT '提醒内容',
  `link_url` varchar(500) DEFAULT NULL COMMENT '链接地址',
  `is_read` tinyint DEFAULT '0' COMMENT '是否已读：0-未读，1-已读',
  `status` tinyint DEFAULT '0' COMMENT '状态：0-正常 1-已删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`remind_id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='插眼提醒表';

-- ----------------------------
-- Records for campus_eye_remind
-- ----------------------------
BEGIN;
COMMIT;