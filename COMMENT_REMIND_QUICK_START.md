# 评论提醒功能快速开始指南

## 功能说明

评论提醒是一个独立的消息系统，用于通知用户有人回复了他们的评论。

**流程**: 发送者发送消息 → 服务器接收 → 发送给指定对象 → 对象接收消息

## 核心实现

### 1. 发送评论提醒

在评论发表成功后调用：

```javascript
// 主评论
await commentRemindApi.sendCommentRemind({
  senderId: sender.userId,
  senderName: sender.nickName,
  senderAvatar: sender.avatar,
  commentId: createdCommentId,
  parentCommentId: null,  // 主评论没有父评论
  contentId: this.contentObj.contentId,
  content: this.toCommentQuery.coContent
});

// 子评论
await commentRemindApi.sendCommentRemind({
  senderId: sender.userId,
  senderName: sender.nickName,
  senderAvatar: sender.avatar,
  commentId: createdCommentId,
  parentCommentId: this.dialogCommentId,  // 被回复的评论ID
  contentId: this.contentObj.contentId,
  content: this.dialogText
});
```

### 2. 接收评论提醒

#### 轮询方式（每5秒检查一次）
```javascript
checkCommentMessages() {
  commentRemindApi.getCommentRemindList(this.userId).then(response => {
    // 处理响应数据
    let notificationList = [];
    if (response && Array.isArray(response)) {
      notificationList = response;
    } else if (response && response.data && Array.isArray(response.data)) {
      notificationList = response.data;
    }
    
    // 检测新消息
    const newMessages = notificationList.filter(msg => {
      return !this.commentNotifications.some(n => n.remindId === msg.remindId);
    });
    
    // 处理新消息
    newMessages.forEach(msg => {
      this.handleCommentMessage(msg);
    });
  });
}
```

#### WebSocket实时接收
```javascript
handleRealtimeMessage(message) {
  if (message.type === 'comment') {
    this.handleCommentMessage(message);
  }
}
```

### 3. 显示评论提醒

在通知面板中显示评论消息列表：

```vue
<div v-if="activeTab === 'comment'" class="notice-list">
  <div
    v-for="notification in commentNotifications"
    :key="notification.remindId"
    class="notice-item"
    :class="{ unread: !notification.isRead }"
    @click="handleCommentNotificationClick(notification)"
  >
    <div class="notice-avatar">
      <el-avatar :size="32" :src="handleCampusUrl(notification.senderAvatar)"></el-avatar>
    </div>
    <div class="notice-content">
      <div class="notice-text">
        <span class="sender-name">{{ notification.senderName }}</span>
        <span>回复了你的评论</span>
      </div>
      <div class="notice-preview">{{ truncateText(notification.content, 50) }}</div>
      <div class="notice-time">{{ formatTime(notification.createTime) }}</div>
    </div>
    <div class="notice-status">
      <div v-if="!notification.isRead" class="unread-dot"></div>
    </div>
  </div>
</div>
```

## API接口

### 发送评论提醒
```
POST /campus/comment/remind/send
Content-Type: application/json

{
  "senderId": 1001,
  "senderName": "张三",
  "senderAvatar": "https://example.com/avatar.jpg",
  "commentId": 2001,
  "parentCommentId": 2000,
  "contentId": 3001,
  "content": "这条评论很有意思！"
}
```

### 获取评论消息列表
```
GET /campus/comment/remind/list?userId=1002
```

### 标记单个消息为已读
```
PUT /campus/comment/remind/read?remindId=4001
```

### 标记所有消息为已读
```
PUT /campus/comment/remind/readAll?userId=1002
```

### 清空所有消息
```
DELETE /campus/comment/remind/clearAll?userId=1002
```

## 关键方法

### handleCommentMessage(message)
处理单个评论消息，更新UI和未读计数

### checkCommentMessages()
轮询检查新的评论消息

### handleCommentNotificationClick(notification)
处理消息点击，标记为已读并跳转页面

### markCommentNotificationAsRead(remindId)
标记单个消息为已读

## 数据结构

### 评论消息对象
```javascript
{
  remindId: 4001,              // 提醒ID
  senderId: 1001,              // 发送者ID
  senderName: "张三",          // 发送者昵称
  senderAvatar: "url",         // 发送者头像
  commentId: 2001,             // 评论ID
  parentCommentId: 2000,       // 父评论ID（可为null）
  contentId: 3001,             // 原帖ID
  content: "评论内容",         // 评论内容
  createTime: "2024-01-15",    // 创建时间
  isRead: 0                    // 是否已读（0-未读，1-已读）
}
```

## 集成检查清单

- [x] 在 Comment.vue 中添加发送主评论提醒
- [x] 在 CommentUser.vue 中添加发送子评论提醒
- [x] 在 myheader.vue 中添加评论消息接收逻辑
- [x] 在 myheader.vue 中添加评论消息显示UI
- [x] 在 myheader.vue 中添加轮询检查
- [x] 在 myheader.vue 中添加WebSocket处理
- [x] 在 myheader.vue 中添加消息管理功能

## 测试步骤

1. **发送评论提醒**
   - 发表一条主评论，检查是否调用了 `sendCommentRemind` API
   - 发表一条子评论，检查是否调用了 `sendCommentRemind` API

2. **接收评论提醒**
   - 打开通知面板，切换到"评论消息"标签页
   - 检查是否显示了新的评论消息

3. **消息管理**
   - 点击消息，检查是否标记为已读
   - 点击"全部已读"，检查所有消息是否标记为已读
   - 点击"清空"，检查所有消息是否被清空

4. **页面跳转**
   - 点击消息，检查是否跳转到正确的页面
   - 检查是否能正确定位到相应的评论

## 常见问题

### Q: 为什么没有收到评论提醒？
A: 检查以下几点：
1. 后端是否正确接收了发送请求
2. 后端是否正确确定了接收者ID
3. 前端是否正确调用了 `getCommentRemindList` API
4. WebSocket连接是否正常

### Q: 为什么消息显示不正确？
A: 检查以下几点：
1. 消息数据结构是否正确
2. 是否正确处理了不同的响应格式
3. 是否正确初始化了 `commentNotifications` 数组

### Q: 为什么未读计数不正确？
A: 检查以下几点：
1. 是否正确计算了未读消息数量
2. 是否在标记为已读时更新了计数
3. 是否在清空消息时重置了计数

## 参考资源

- 后端API文档: `.kiro/specs/eye-remind-feature/COMMENT_REMIND_API_DOCUMENT.md`
- 实现总结: `COMMENT_REMIND_IMPLEMENTATION.md`
- @功能参考: `api/mention.js`
- 插眼提醒参考: `api/eye.js`
