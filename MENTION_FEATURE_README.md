# @功能实现说明

## 功能概述

本项目实现了完整的@功能，包括：
1. 在评论和发布内容时@用户
2. 被@用户收到通知提醒
3. 通知图标变色提示
4. 通知面板管理

## 主要组件

### 1. MentionInput 组件 (`components/MentionInput.vue`)
- 支持@用户输入
- 实时搜索用户建议
- 自动创建@通知
- 支持分页搜索

### 2. 通知管理 (Store)
- 全局状态管理
- 本地存储支持
- 通知CRUD操作

### 3. 头部通知 (myheader.vue)
- 通知图标显示
- 未读数量徽章
- 通知面板
- 图标变色逻辑

## 使用方法

### 在评论中使用@
```vue
<MentionInput
  v-model="commentContent"
  placeholder="发布你的评论"
  contentType="comment"
  :contentId="contentId"
  @mentions="handleMentions"
/>
```

### 在发布内容中使用@
```vue
<MentionInput
  v-model="publishContent"
  placeholder="请输入内容"
  contentType="publish"
  :contentId="null"
  @mentions="handleMentions"
/>
```

## API接口

### 发送@通知
```javascript
POST /api/mention/send
{
  "senderId": "发送者ID",
  "receiverId": "接收者ID",
  "contentType": "comment|publish",
  "contentId": "内容ID",
  "commentId": "评论ID（可选）",
  "content": "内容文本"
}
```

### 获取@通知列表
```javascript
GET /api/mention/list?userId={userId}&page={page}&size={size}
```

### 标记通知为已读
```javascript
PUT /api/mention/read/{notificationId}
```

## 通知图标状态

- **普通状态**: `../assets/images/notice.png`
- **有未读通知**: `../assets/images/rednotice.png`

## 本地存储

通知数据会保存在浏览器的localStorage中，确保页面刷新后数据不丢失。

## 注意事项

1. 确保后端API接口已实现
2. 用户头像URL需要正确配置
3. 通知ID需要唯一性保证
4. 建议添加防抖处理避免频繁API调用

## 扩展功能

- 支持@群组
- 支持@话题标签
- 支持通知推送
- 支持通知设置






