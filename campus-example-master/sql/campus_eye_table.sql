-- ----------------------------
-- Table structure for campus_eye
-- ----------------------------
DROP TABLE IF EXISTS `campus_eye`;
CREATE TABLE `campus_eye` (
  `comment_id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '插眼用户 ID',
  `target_type` tinyint NOT NULL COMMENT '1 = 帖子，2 = 评论',
  `target_id` bigint NOT NULL COMMENT '帖子 ID / 评论 ID',
  `is_notify` tinyint DEFAULT '1' COMMENT '是否开启提醒',
  `is_cancel` tinyint DEFAULT '0' COMMENT '是否取消插眼',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '插眼时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_user` bigint DEFAULT NULL COMMENT '更新人',
  `del_flag` bit(1) DEFAULT b'0' COMMENT '逻辑删除(1:已删除，0:未删除)',
  PRIMARY KEY (`comment_id`),
  KEY `idx_user_target` (`user_id`,`target_type`,`target_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='插眼记录表';