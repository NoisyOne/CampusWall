# 评论提醒功能验证清单

## 代码实现验证

### 1. API服务层 ✓
- [x] `api/commentRemind.js` 已创建
  - [x] `sendCommentRemind()` - 发送评论提醒
  - [x] `getUnreadCommentRemindCount()` - 获取未读计数
  - [x] `getCommentRemindList()` - 获取消息列表
  - [x] `markCommentRemindAsRead()` - 标记单个为已读
  - [x] `markAllCommentRemindsAsRead()` - 标记全部为已读
  - [x] `clearAllCommentReminds()` - 清空所有消息

### 2. 发送层 ✓
- [x] `components/Comment.vue`
  - [x] 导入 `commentRemindApi`
  - [x] 在 `addComment()` 中添加发送逻辑
  - [x] 发送数据包含所有必要字段
  - [x] 错误处理不中断评论流程

- [x] `components/CommentUser.vue`
  - [x] 导入 `commentRemindApi`
  - [x] 在 `addCommentChild()` 中添加发送逻辑
  - [x] 发送数据包含所有必要字段
  - [x] 错误处理不中断评论流程

### 3. 接收层 ✓
- [x] `layouts/myheader.vue`
  - [x] 导入 `commentRemindApi`
  - [x] 在 `data()` 中添加 `commentNotifications: []`
  - [x] 在 `checkNewMessages()` 中调用 `checkCommentMessages()`
  - [x] 实现 `checkCommentMessages()` 方法
  - [x] 实现 `handleCommentMessage()` 方法
  - [x] 实现 `handlePrivateMessage()` 方法（预留）

### 4. 显示层 ✓
- [x] `layouts/myheader.vue` 通知面板
  - [x] 添加"评论消息"标签页
  - [x] 显示评论消息列表
  - [x] 显示发送者头像
  - [x] 显示发送者昵称
  - [x] 显示提示文本
  - [x] 显示内容预览
  - [x] 显示发送时间
  - [x] 显示未读标记

### 5. 交互层 ✓
- [x] `layouts/myheader.vue`
  - [x] 实现 `handleCommentNotificationClick()` 方法
  - [x] 实现 `markCommentNotificationAsRead()` 方法
  - [x] 更新 `fetchCurrentTabNotifications()` 支持评论消息
  - [x] 更新 `clearCurrentTabNotifications()` 支持评论消息
  - [x] 更新 `markAllAsRead()` 支持评论消息

## 功能验证

### 1. 发送功能
- [ ] 发表主评论时调用 `sendCommentRemind()`
  - [ ] 检查 `senderId` 是否正确
  - [ ] 检查 `senderName` 是否正确
  - [ ] 检查 `senderAvatar` 是否正确
  - [ ] 检查 `commentId` 是否正确
  - [ ] 检查 `parentCommentId` 是否为 null
  - [ ] 检查 `contentId` 是否正确
  - [ ] 检查 `content` 是否正确

- [ ] 发表子评论时调用 `sendCommentRemind()`
  - [ ] 检查 `senderId` 是否正确
  - [ ] 检查 `senderName` 是否正确
  - [ ] 检查 `senderAvatar` 是否正确
  - [ ] 检查 `commentId` 是否正确
  - [ ] 检查 `parentCommentId` 是否正确
  - [ ] 检查 `contentId` 是否正确
  - [ ] 检查 `content` 是否正确

### 2. 接收功能
- [ ] 轮询能正确接收新消息
  - [ ] 检查 `checkCommentMessages()` 是否被调用
  - [ ] 检查 API 响应是否正确处理
  - [ ] 检查新消息是否被检测到
  - [ ] 检查消息是否被添加到列表

- [ ] WebSocket能实时推送消息
  - [ ] 检查 WebSocket 连接是否正常
  - [ ] 检查消息类型是否为 'comment'
  - [ ] 检查消息是否被正确处理
  - [ ] 检查消息是否被添加到列表

### 3. 显示功能
- [ ] 通知面板显示评论消息
  - [ ] 检查"评论消息"标签页是否显示
  - [ ] 检查消息列表是否显示
  - [ ] 检查发送者头像是否显示
  - [ ] 检查发送者昵称是否显示
  - [ ] 检查提示文本是否显示
  - [ ] 检查内容预览是否显示
  - [ ] 检查发送时间是否显示
  - [ ] 检查未读标记是否显示

- [ ] 未读计数正确更新
  - [ ] 检查新消息时未读计数是否增加
  - [ ] 检查标记为已读时未读计数是否减少
  - [ ] 检查清空消息时未读计数是否重置
  - [ ] 检查通知图标是否正确显示

### 4. 交互功能
- [ ] 点击消息
  - [ ] 检查消息是否标记为已读
  - [ ] 检查通知面板是否关闭
  - [ ] 检查是否跳转到正确页面
  - [ ] 检查是否能正确定位到评论

- [ ] 全部已读
  - [ ] 检查所有消息是否标记为已读
  - [ ] 检查未读计数是否重置为0
  - [ ] 检查通知图标是否更新

- [ ] 清空消息
  - [ ] 检查所有消息是否被清空
  - [ ] 检查未读计数是否重置为0
  - [ ] 检查通知图标是否更新

## 数据验证

### 1. 发送数据
- [ ] 主评论提醒数据
  ```javascript
  {
    senderId: number,
    senderName: string,
    senderAvatar: string,
    commentId: number,
    parentCommentId: null,
    contentId: number,
    content: string
  }
  ```

- [ ] 子评论提醒数据
  ```javascript
  {
    senderId: number,
    senderName: string,
    senderAvatar: string,
    commentId: number,
    parentCommentId: number,
    contentId: number,
    content: string
  }
  ```

### 2. 接收数据
- [ ] 消息列表格式
  ```javascript
  [
    {
      remindId: number,
      senderId: number,
      senderName: string,
      senderAvatar: string,
      commentId: number,
      parentCommentId: number,
      contentId: number,
      content: string,
      createTime: string,
      isRead: number
    }
  ]
  ```

### 3. 状态数据
- [ ] `commentNotifications` 数组
  - [ ] 初始值为空数组
  - [ ] 新消息正确添加
  - [ ] 消息正确标记为已读
  - [ ] 消息正确清空

- [ ] `unreadCommentCount` 计数
  - [ ] 初始值为0
  - [ ] 新消息时正确增加
  - [ ] 标记为已读时正确减少
  - [ ] 清空消息时正确重置

## 错误处理验证

- [ ] 发送失败
  - [ ] 不中断评论流程
  - [ ] 显示错误日志
  - [ ] 用户能继续操作

- [ ] 接收失败
  - [ ] 不影响其他消息接收
  - [ ] 显示错误日志
  - [ ] 下次轮询重试

- [ ] 标记为已读失败
  - [ ] 本地状态仍然更新
  - [ ] 显示错误日志
  - [ ] 用户能继续操作

## 性能验证

- [ ] 轮询间隔
  - [ ] 检查轮询间隔是否为5秒
  - [ ] 检查是否有多个轮询定时器
  - [ ] 检查轮询是否在用户离线时停止

- [ ] 消息列表
  - [ ] 检查消息列表是否过大
  - [ ] 检查是否需要分页加载
  - [ ] 检查内存占用是否正常

- [ ] WebSocket连接
  - [ ] 检查连接是否正常建立
  - [ ] 检查连接是否正常关闭
  - [ ] 检查重连机制是否正常

## 兼容性验证

- [ ] 浏览器兼容性
  - [ ] Chrome
  - [ ] Firefox
  - [ ] Safari
  - [ ] Edge

- [ ] 设备兼容性
  - [ ] 桌面
  - [ ] 平板
  - [ ] 手机

## 集成验证

- [ ] 与@功能的集成
  - [ ] 两个功能是否独立
  - [ ] 是否有冲突

- [ ] 与插眼提醒的集成
  - [ ] 两个功能是否独立
  - [ ] 是否有冲突

- [ ] 与通知面板的集成
  - [ ] 标签页是否正确显示
  - [ ] 消息是否正确显示
  - [ ] 功能是否正确工作

## 文档验证

- [x] 实现总结文档已创建
- [x] 快速开始指南已创建
- [x] 验证清单已创建
- [ ] 后端API文档已确认
- [ ] 测试用例已准备

## 最终检查

- [ ] 所有代码已审查
- [ ] 所有功能已测试
- [ ] 所有文档已完成
- [ ] 所有问题已解决
- [ ] 代码已提交

## 签名

- 实现者: _______________
- 审查者: _______________
- 测试者: _______________
- 日期: _______________
