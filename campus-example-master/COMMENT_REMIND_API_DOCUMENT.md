# 评论提醒功能API接口文档

## 概述
评论提醒功能允许用户在收到他人对自己帖子或评论的回复时获得实时提醒通知。该功能包括提醒发送、查询、标记已读、清除等功能。

## Controller类信息
- **类名**: `CommentRemindController`
- **包路径**: `com.oddfar.campus.business.controller.web`
- **注解**: `@RestController`, `@RequestMapping("campus/comment/remind")`
- **Swagger标签**: `评论提醒管理`

## 接口基础信息
- **基础路径**: `/campus/comment/remind`
- **Content-Type**: `application/json`
- **认证方式**: 匿名访问（Anonymous）

## 数据模型

### CommentRemindDTO（请求数据传输对象）
| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| senderId | Long | 是 | 发送者ID |
| senderName | String | 是 | 发送者姓名 |
| commentId | Long | 是 | 评论ID |
| parentCommentId | Long | 是 | 父评论ID |
| contentId | Long | 是 | 原帖ID |
| content | String | 是 | 提醒内容 |
| senderAvatar | String | 否 | 发送者头像 |

### CommentRemindVO（响应数据视图对象）
| 字段名 | 类型 | 说明 |
|--------|------|------|
| remindId | Long | 提醒ID |
| senderId | Long | 发送者ID |
| senderName | String | 发送者姓名 |
| senderAvatar | String | 发送者头像 |
| commentId | Long | 评论ID |
| parentCommentId | Long | 父评论ID |
| contentId | Long | 原帖ID |
| content | String | 提醒内容 |
| createTime | Date | 创建时间 |
| isRead | Integer | 是否已读：0-未读，1-已读 |
| postAuthorNickname | String | 原帖作者昵称 |
| postContent | String | 原帖内容 |
| postImageUrl | String | 原帖图片URL |
| commentAuthorNickname | String | 评论作者昵称 |
| parentCommentContent | String | 父评论内容 |
| parentCommentAuthorNickname | String | 父评论作者昵称 |

## API接口列表

### 接口概览表
| 序号 | 接口名称 | 请求方法 | 接口地址 | Controller方法名 |
|------|----------|----------|----------|------------------|
| 1 | 发送评论提醒 | POST | `/campus/comment/remind/send` | `sendCommentRemind` |
| 2 | 获取未读评论提醒数量 | GET | `/campus/comment/remind/unreadCount` | `getUnreadCommentRemindCount` |
| 3 | 获取评论提醒列表 | GET | `/campus/comment/remind/list` | `getCommentRemindList` |
| 4 | 标记评论提醒为已读 | PUT | `/campus/comment/remind/read` | `markCommentRemindAsRead` |
| 5 | 标记所有评论提醒为已读 | PUT | `/campus/comment/remind/readAll` | `markAllCommentRemindsAsRead` |
| 6 | 清除所有评论提醒 | DELETE | `/campus/comment/remind/clearAll` | `clearAllCommentReminds` |
| 7 | 测试接口连通性 | GET | `/campus/comment/remind/test` | `testConnection` |

### 1. 发送评论提醒
**接口地址**: `POST /campus/comment/remind/send`
**Controller方法名**: `sendCommentRemind`

**请求参数**:
```json
{
  "senderId": 1001,
  "senderName": "张三",
  "commentId": 2001,
  "parentCommentId": 2000,
  "contentId": 3001,
  "content": "这条评论很有意思！",
  "senderAvatar": "https://example.com/avatar.jpg"
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "remindId": 4001,
    "senderId": 1001,
    "senderName": "张三",
    "senderAvatar": "https://example.com/avatar.jpg",
    "commentId": 2001,
    "parentCommentId": 2000,
    "contentId": 3001,
    "content": "这条评论很有意思！",
    "createTime": "2024-01-15 10:30:00",
    "isRead": 0
  }
}
```

### 2. 获取未读评论提醒数量
**接口地址**: `GET /campus/comment/remind/unreadCount`
**Controller方法名**: `getUnreadCommentRemindCount`

**请求参数**:
```
userId=1002
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "count": 5
}
```

### 3. 获取评论提醒列表
**接口地址**: `GET /campus/comment/remind/list`
**Controller方法名**: `getCommentRemindList`

**请求参数**:
```
userId=1002
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "remindId": 4001,
      "senderId": 1001,
      "senderName": "张三",
      "senderAvatar": "https://example.com/avatar.jpg",
      "commentId": 2001,
      "parentCommentId": 2000,
      "contentId": 3001,
      "content": "这条评论很有意思！",
      "createTime": "2024-01-15 10:30:00",
      "isRead": 0,
      "postAuthorNickname": "李四",
      "postContent": "今天天气真好",
      "postImageUrl": "https://example.com/image.jpg",
      "commentAuthorNickname": "王五",
      "parentCommentContent": "同意你的看法",
      "parentCommentAuthorNickname": "赵六"
    }
  ]
}
```

### 4. 标记评论提醒为已读
**接口地址**: `PUT /campus/comment/remind/read`
**Controller方法名**: `markCommentRemindAsRead`

**请求参数**:
```
remindId=4001
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "评论提醒已标记为已读"
}
```

### 5. 标记所有评论提醒为已读
**接口地址**: `PUT /campus/comment/remind/readAll`
**Controller方法名**: `markAllCommentRemindsAsRead`

**请求参数**:
```
userId=1002
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "所有评论提醒已标记为已读"
}
```

### 6. 清除所有评论提醒
**接口地址**: `DELETE /campus/comment/remind/clearAll`
**Controller方法名**: `clearAllCommentReminds`

**请求参数**:
```
userId=1002
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "所有评论提醒已清除"
}
```

### 7. 测试接口连通性
**接口地址**: `GET /campus/comment/remind/test`
**Controller方法名**: `testConnection`

**响应示例**:
```json
{
  "code": 200,
  "msg": "评论提醒服务运行正常"
}
```

## 错误响应格式
当请求出现错误时，统一返回以下格式：
```json
{
  "code": 500,
  "msg": "错误描述信息"
}
```

## WebSocket实时通知
系统支持WebSocket实时推送评论提醒：
- **消息类型**: `comment_remind`
- **推送时机**: 当有新的评论提醒产生时
- **接收用户**: 帖子作者和被回复的评论作者

## 数据库表结构
```sql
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
```

## 注意事项
1. 所有接口均为匿名访问，实际使用时可能需要根据业务需求添加权限控制
2. 提醒内容长度建议控制在500字符以内
3. 系统会自动过滤掉给自己发送的提醒
4. WebSocket连接需要在前端建立相应的监听机制
5. 建议定期清理已读且较久远的提醒记录以节省存储空间
