# 插眼提醒红点显示 - 手动测试指南

## 修复概述

### 问题
收到插眼提醒消息时（socket检测到有新消息），通知图标应该立即出现红点，但目前需要点击插眼后续才能显示红点。

### 根本原因
在 `initMentionNotifications()` 方法中，虽然从后端获取了插眼提醒消息列表并计算了未读数量，但 `eyeRemindNotifications` 数组本身没有被初始化。

### 修复方案
在 `initMentionNotifications()` 方法中添加一行代码来初始化 `eyeRemindNotifications` 数组：
```javascript
this.eyeRemindNotifications = notificationList;
```

## 手动测试步骤

### 前置条件
- 两个用户账号（用户 A 和用户 B）
- 用户 B 已登录并打开应用
- 浏览器开发者工具已打开（F12）

### 测试场景 1：页面加载时显示红点

**步骤**：
1. 用户 A 发送一条插眼提醒给用户 B
2. 用户 B 刷新页面（F5）
3. 观察通知图标

**预期结果**：
- 通知图标应该立即显示红点（rednotice.png）
- 浏览器控制台应该显示日志：`初始化插眼提醒未读计数失败` 或成功初始化的日志
- 打开通知面板，应该能看到插眼后续消息列表

**验证方法**：
```javascript
// 在浏览器控制台执行以下命令
// 查看插眼提醒消息列表
console.log('eyeRemindNotifications:', document.querySelector('[class*="header"]').__vue__.eyeRemindNotifications);

// 查看未读计数
console.log('eyeFollowUpCount:', document.querySelector('[class*="header"]').__vue__.eyeFollowUpCount);

// 查看通知图标源
console.log('noticeIconSrc:', document.querySelector('[class*="header"]').__vue__.noticeIconSrc);
```

### 测试场景 2：实时接收消息显示红点

**步骤**：
1. 用户 B 已登录，页面打开，通知图标不显示红点
2. 用户 A 发送一条插眼提醒给用户 B
3. 观察通知图标

**预期结果**：
- 通知图标应该在 1 秒内显示红点
- 浏览器控制台应该显示日志：`收到插眼提醒消息`、`增加未读计数`、`已调用 updateNoticeIcon`
- 不需要刷新页面或点击任何按钮

**验证方法**：
```javascript
// 在浏览器控制台查看日志
// 应该看到类似的日志序列：
// 收到插眼提醒消息: {...}
// 增加未读计数，当前 eyeFollowUpCount: 1
// 已调用 updateNoticeIcon，当前 noticeIconSrc: rednotice.png
```

### 测试场景 3：轮询检查显示红点

**步骤**：
1. 用户 B 已登录，页面打开
2. 在浏览器控制台中禁用 WebSocket（模拟连接失败）：
   ```javascript
   // 关闭 WebSocket 连接
   document.querySelector('[class*="header"]').__vue__.wsConnection.close();
   ```
3. 用户 A 发送一条插眼提醒给用户 B
4. 等待 5 秒钟
5. 观察通知图标

**预期结果**：
- 通知图标应该在 5 秒内显示红点（通过轮询机制）
- 浏览器控制台应该显示日志：`轮询发现 X 条新的插眼提醒消息`

### 测试场景 4：打开面板时移除红点

**步骤**：
1. 通知图标显示红点
2. 用户点击通知图标打开面板
3. 观察通知图标和面板

**预期结果**：
- 红点应该立即消失
- 通知面板应该打开
- 所有消息应该标记为已读
- 浏览器控制台应该显示日志：`标记所有插眼后续消息为已读`

### 测试场景 5：刷新后红点不重新出现

**步骤**：
1. 用户点击通知条目查看完整信息
2. 用户刷新页面（F5）
3. 观察通知图标

**预期结果**：
- 红点不应该重新出现
- 通知图标应该显示普通图标（notice.png）
- 打开通知面板，消息应该显示为已读状态

## 浏览器控制台调试

### 查看关键变量

```javascript
// 获取 header 组件实例
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 查看所有相关变量
console.log({
  eyeRemindNotifications: headerComponent.eyeRemindNotifications,
  eyeFollowUpCount: headerComponent.eyeFollowUpCount,
  unreadMentionCount: headerComponent.unreadMentionCount,
  unreadCommentCount: headerComponent.unreadCommentCount,
  totalUnreadCount: headerComponent.totalUnreadCount,
  noticeIconSrc: headerComponent.noticeIconSrc,
  showNoticePanel: headerComponent.showNoticePanel,
  activeTab: headerComponent.activeTab
});
```

### 手动触发消息处理

```javascript
// 模拟收到一条插眼提醒消息
const mockMessage = {
  type: 'eye_remind',
  remindId: 'test-' + Date.now(),
  senderId: 'user-1',
  senderName: '测试用户',
  senderAvatar: 'avatar.jpg',
  targetType: 1,
  targetId: 'content-1',
  content: '这是一条测试提醒',
  linkUrl: 'http://example.com',
  createTime: Date.now(),
  isRead: false
};

// 调用处理方法
headerComponent.handleEyeRemindMessage(mockMessage);

// 查看结果
console.log('处理后的 eyeFollowUpCount:', headerComponent.eyeFollowUpCount);
console.log('处理后的 noticeIconSrc:', headerComponent.noticeIconSrc);
```

### 手动标记消息为已读

```javascript
// 获取第一条消息的 remindId
const firstRemindId = headerComponent.eyeRemindNotifications[0]?.remindId;

// 标记为已读
if (firstRemindId) {
  headerComponent.markEyeRemindAsRead(firstRemindId);
  
  // 查看结果
  console.log('标记后的 eyeFollowUpCount:', headerComponent.eyeFollowUpCount);
  console.log('标记后的 noticeIconSrc:', headerComponent.noticeIconSrc);
}
```

## 常见问题排查

### 问题 1：红点不显示
**可能原因**：
- `eyeRemindNotifications` 数组为空
- `eyeFollowUpCount` 计算错误
- `updateNoticeIcon()` 没有被调用

**排查步骤**：
```javascript
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 检查消息列表
console.log('消息列表长度:', headerComponent.eyeRemindNotifications.length);
console.log('消息列表内容:', headerComponent.eyeRemindNotifications);

// 检查未读计数
console.log('未读计数:', headerComponent.eyeFollowUpCount);

// 检查总未读计数
console.log('总未读计数:', headerComponent.totalUnreadCount);

// 手动调用更新方法
headerComponent.updateNoticeIcon();
console.log('更新后的图标源:', headerComponent.noticeIconSrc);
```

### 问题 2：消息重复显示
**可能原因**：
- WebSocket 和轮询同时处理了相同的消息
- 消息去重逻辑失效

**排查步骤**：
```javascript
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 检查消息列表中是否有重复的 remindId
const remindIds = headerComponent.eyeRemindNotifications.map(n => n.remindId);
const duplicates = remindIds.filter((id, index) => remindIds.indexOf(id) !== index);

console.log('重复的 remindId:', duplicates);
console.log('消息总数:', headerComponent.eyeRemindNotifications.length);
```

### 问题 3：刷新后红点重新出现
**可能原因**：
- 消息没有被正确标记为已读
- 后端没有保存已读状态

**排查步骤**：
```javascript
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 检查消息的已读状态
headerComponent.eyeRemindNotifications.forEach((msg, index) => {
  console.log(`消息 ${index}: remindId=${msg.remindId}, isRead=${msg.isRead}`);
});

// 检查未读消息数量
const unreadCount = headerComponent.eyeRemindNotifications.filter(n => !n.isRead).length;
console.log('未读消息数量:', unreadCount);
```

## 性能监控

### 监控消息处理时间

```javascript
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 记录原始方法
const originalHandle = headerComponent.handleEyeRemindMessage;

// 包装方法以测量时间
headerComponent.handleEyeRemindMessage = function(message) {
  const startTime = performance.now();
  originalHandle.call(this, message);
  const endTime = performance.now();
  console.log(`处理消息耗时: ${(endTime - startTime).toFixed(2)}ms`);
};
```

### 监控红点更新时间

```javascript
const headerComponent = document.querySelector('[class*="header"]').__vue__;

// 记录原始方法
const originalUpdate = headerComponent.updateNoticeIcon;

// 包装方法以测量时间
headerComponent.updateNoticeIcon = function() {
  const startTime = performance.now();
  originalUpdate.call(this);
  const endTime = performance.now();
  console.log(`更新红点耗时: ${(endTime - startTime).toFixed(2)}ms, 图标源: ${this.noticeIconSrc}`);
};
```

## 相关文件

- `nuxt_campus_example-master/layouts/myheader.vue` - 主要实现文件
- `nuxt_campus_example-master/api/eye.js` - API 方法定义
- `nuxt_campus_example-master/EYE_REMIND_NOTIFICATION_FIX.md` - 修复详细文档

## 修复验证清单

- [ ] 页面加载时显示红点（如果有未读消息）
- [ ] 实时接收消息时显示红点
- [ ] 轮询检查时显示红点
- [ ] 打开面板时移除红点
- [ ] 刷新后红点不重新出现
- [ ] 消息不重复显示
- [ ] 消息正确标记为已读
- [ ] 性能正常（消息处理 < 100ms）

## 后续改进

1. **添加单元测试**：使用 Jest 或 Vitest 编写自动化测试
2. **添加集成测试**：测试 WebSocket、轮询和 API 的完整流程
3. **性能优化**：优化消息处理和渲染性能
4. **错误处理**：添加更详细的错误日志和用户提示
5. **用户体验**：添加消息通知声音和桌面通知
