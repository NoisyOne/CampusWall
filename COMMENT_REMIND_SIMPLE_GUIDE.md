# 评论提醒功能 - 简单实现指南

## 功能说明

评论提醒是一个独立的消息系统，用于发送者向指定对象发送消息。

**流程**: 发送者发送消息 → 服务器接收 → 发送给指定对象 → 对象接收消息

## API 接口

### 1. 发送评论提醒
**接口**: `POST /campus/comment/remind/send`

**请求参数**:
```javascript
{
  senderId: 1001,              // 发送者ID
  senderName: "张三",          // 发送者昵称
  commentId: 2001,             // 评论ID
  parentCommentId: 2000,       // 父评论ID（可选）
  contentId: 3001,             // 原帖ID
  content: "这条评论很有意思！", // 提醒内容
  senderAvatar: "avatar.jpg"   // 发送者头像
}
```

**响应示例**:
```javascript
{
  code: 200,
  msg: "success",
  data: {
    remindId: 4001,
    senderId: 1001,
    senderName: "张三",
    // ... 其他字段
  }
}
```

### 2. 获取未读提醒数量
**接口**: `GET /campus/comment/remind/unreadCount?userId=1002`

### 3. 获取提醒列表
**接口**: `GET /campus/comment/remind/list?userId=1002`

### 4. 标记提醒为已读
**接口**: `PUT /campus/comment/remind/read?remindId=4001`

### 5. 标记所有提醒为已读
**接口**: `PUT /campus/comment/remind/readAll?userId=1002`

### 6. 清除所有提醒
**接口**: `DELETE /campus/comment/remind/clearAll?userId=1002`

## 前端实现

### API 服务文件
**文件**: `api/commentRemind.js`

```javascript
import request from '@/utils/request'

const api_name = `/campus/comment/remind`

export default {
  // 发送评论提醒
  sendCommentRemind(data) {
    return request({
      url: `${api_name}/send`,
      method: 'post',
      data
    })
  },

  // 获取未读评论提醒数量
  getUnreadCommentRemindCount(userId) {
    return request({
      url: `${api_name}/unreadCount`,
      method: 'get',
      params: { userId }
    })
  },

  // 获取评论提醒列表
  getCommentRemindList(userId) {
    return request({
      url: `${api_name}/list`,
      method: 'get',
      params: { userId }
    })
  },

  // 标记评论提醒为已读
  markCommentRemindAsRead(remindId) {
    return request({
      url: `${api_name}/read`,
      method: 'put',
      params: { remindId }
    })
  },

  // 标记所有评论提醒为已读
  markAllCommentRemindsAsRead(userId) {
    return request({
      url: `${api_name}/readAll`,
      method: 'put',
      params: { userId }
    })
  },

  // 清除所有评论提醒
  clearAllCommentReminds(userId) {
    return request({
      url: `${api_name}/clearAll`,
      method: 'delete',
      params: { userId }
    })
  }
}
```

## 使用示例

### 发送评论提醒

```javascript
import commentRemindApi from '@/api/commentRemind'

// 在任何需要发送提醒的地方调用
async function sendCommentRemind() {
  try {
    const userInfo = this.globalVariable?.userInfoGlobal || {}
    
    const data = {
      senderId: userInfo.userId,
      senderName: userInfo.nickName || userInfo.userName,
      commentId: 2001,
      parentCommentId: 2000,
      contentId: 3001,
      content: '这条评论很有意思！',
      senderAvatar: userInfo.avatar || ''
    }
    
    const response = await commentRemindApi.sendCommentRemind(data)
    console.log('提醒发送成功:', response)
    this.$message.success('提醒已发送')
  } catch (error) {
    console.error('发送失败:', error)
    this.$message.error('发送失败，请重试')
  }
}
```

### 获取提醒列表

```javascript
async function getRemindList() {
  try {
    const userId = this.globalVariable?.userInfoGlobal?.userId
    const response = await commentRemindApi.getCommentRemindList(userId)
    console.log('提醒列表:', response.data)
  } catch (error) {
    console.error('获取失败:', error)
  }
}
```

### 标记提醒为已读

```javascript
async function markAsRead(remindId) {
  try {
    await commentRemindApi.markCommentRemindAsRead(remindId)
    console.log('已标记为已读')
  } catch (error) {
    console.error('标记失败:', error)
  }
}
```

## 集成点

### 在评论发表后发送提醒

在 `Comment.vue` 或 `CommentUser.vue` 的评论发表成功后调用：

```javascript
// 评论发表成功后
const response = await operateApi.toComment(payload)

// 发送评论提醒给帖子作者或评论作者
await commentRemindApi.sendCommentRemind({
  senderId: userInfo.userId,
  senderName: userInfo.nickName,
  commentId: response.commentId,
  parentCommentId: parentCommentId || null,
  contentId: contentId,
  content: '有人回复了你的评论',
  senderAvatar: userInfo.avatar
})
```

### 在通知面板显示提醒

在通知面板组件中集成评论提醒列表：

```javascript
// 获取评论提醒列表
const remindList = await commentRemindApi.getCommentRemindList(userId)

// 显示在通知面板中
// 用户点击提醒时标记为已读
await commentRemindApi.markCommentRemindAsRead(remindId)
```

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

## 总结

评论提醒功能已实现，包括：
- ✅ 后端 API 接口定义
- ✅ 前端 API 服务封装 (`api/commentRemind.js`)
- ✅ 完整的消息流程（发送 → 接收 → 标记已读）
- ✅ 错误处理机制

现在可以在任何需要发送提醒的地方调用 `commentRemindApi.sendCommentRemind()` 方法。
