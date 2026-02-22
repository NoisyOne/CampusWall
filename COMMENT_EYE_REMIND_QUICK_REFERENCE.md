# 一级评论插眼提醒功能 - 快速参考

## 功能说明

一级评论现在支持插眼提醒功能。评论作者可以向所有插眼该评论的用户发送提醒。

## 用户操作流程

### 发送提醒

1. 找到自己发布的一级评论
2. 点击评论右侧的提醒按钮（警告图标 ⚠️）
3. 在弹出的对话框中输入提醒内容
4. （可选）输入后续内容链接
5. 点击"发送"按钮

### 接收提醒

1. 已插眼该评论的用户会收到通知
2. 通知会显示在通知面板中
3. 点击通知可以查看详细内容

## 技术实现

### 核心方法

**onAlertButtonClick(commentId)**
- 获取当前用户的插眼列表
- 检查是否有针对该评论的插眼记录
- 如果有，打开提醒对话框
- 如果没有，显示警告信息

### 关键组件

| 组件 | 文件 | 功能 |
|------|------|------|
| Comment | `components/Comment.vue` | 一级评论组件 |
| EyeRemindModal | `components/EyeRemindModal.vue` | 提醒对话框 |
| eyeApi | `api/eye.js` | 插眼相关 API |

### API 调用

```javascript
// 获取插眼列表
eyeApi.getEyeList(pageNum, pageSize)

// 发送提醒
eyeApi.sendEyeRemind(data)
```

## 代码位置

### Comment.vue 中的关键代码

**导入**：
```javascript
import EyeRemindModal from "@/components/EyeRemindModal";
```

**组件注册**：
```javascript
components: { CommentUser, CommentChild, MentionInput, EyeRemindModal }
```

**数据属性**：
```javascript
currentRemindCommentId: null
```

**方法**：
```javascript
async onAlertButtonClick(commentId) { ... }
handleMainCommentRemindSent(response) { ... }
isOwnComment(comment) { ... }
```

**模板**：
```html
<!-- 提醒按钮 -->
<div
  v-if="isOwnComment(item)"
  @click="onAlertButtonClick(item.commentId)"
>
  <svg-icon icon-class="alertCy" />
</div>

<!-- 提醒对话框 -->
<EyeRemindModal
  ref="mainCommentRemindModal"
  :contentId="currentRemindCommentId"
  :contentType="2"
  @remind-sent="handleMainCommentRemindSent"
/>
```

## 常见问题

### Q: 为什么看不到提醒按钮？
A: 提醒按钮仅在以下条件下显示：
- 评论属于当前登录用户
- 用户已登录

### Q: 为什么点击提醒按钮没有反应？
A: 可能的原因：
- 该评论没有被任何用户插眼
- 网络连接问题
- 浏览器控制台有错误

### Q: 提醒内容有字数限制吗？
A: 是的，提醒内容最多 500 个字符。

### Q: 可以发送多次提醒吗？
A: 可以。每次点击提醒按钮都可以发送新的提醒。

## 测试清单

- [ ] 一级评论显示提醒按钮
- [ ] 点击提醒按钮打开对话框
- [ ] 可以输入提醒内容
- [ ] 可以输入链接（可选）
- [ ] 点击发送按钮成功发送
- [ ] 插眼用户收到通知
- [ ] 没有插眼用户时显示警告

## 相关文档

- [详细测试指南](./COMMENT_EYE_REMIND_TEST.md)
- [完成总结](./TASK_3_COMPLETION_SUMMARY.md)
- [插眼提醒 API 文档](./EYE_REMIND_API_DOCUMENT.md)

## 修改历史

| 日期 | 修改内容 | 文件 |
|------|---------|------|
| 2026-02-21 | 集成一级评论插眼提醒功能 | Comment.vue |
| 2026-02-21 | 添加测试文件 | comment-eye-remind.test.js |
| 2026-02-21 | 添加测试指南 | COMMENT_EYE_REMIND_TEST.md |
