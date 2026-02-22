# 通知面板行为调整

## 修改内容

### 问题
点击通知图标打开面板时，会自动显示"所有消息已被标记为已读"的提示，这不是用户期望的行为。

### 解决方案
移除 `toggleNoticePanel()` 方法中自动调用 `markAllAsRead()` 的代码。

### 修改文件
`nuxt_campus_example-master/layouts/myheader.vue`

### 修改位置
`toggleNoticePanel()` 方法（第 535-544 行）

### 修改前
```javascript
toggleNoticePanel() {
  this.showNoticePanel = !this.showNoticePanel;
  if (this.showNoticePanel) {
    // 设置当前标签为@消息
    this.activeTab = 'mention';
    // 直接加载@消息列表
    this.fetchCurrentTabNotifications();
    
    // 打开面板时立即标记所有消息为已读
    this.$nextTick(() => {
      this.markAllAsRead();
    });
  }
}
```

### 修改后
```javascript
toggleNoticePanel() {
  this.showNoticePanel = !this.showNoticePanel;
  if (this.showNoticePanel) {
    // 设置当前标签为@消息
    this.activeTab = 'mention';
    // 直接加载@消息列表
    this.fetchCurrentTabNotifications();
  }
}
```

## 行为变化

### 修改前
1. 用户点击通知图标
2. 面板打开
3. 自动标记所有消息为已读
4. 显示"所有消息已被标记为已读"提示
5. 红点消失

### 修改后
1. 用户点击通知图标
2. 面板打开
3. 加载消息列表
4. 红点保持显示
5. 用户可以：
   - 点击单个消息条目查看详情（该消息标记为已读）
   - 点击"全部已读"按钮手动标记所有消息为已读
   - 点击"清空"按钮清空消息列表

## 消息已读状态处理

消息的已读状态现在仅通过以下方式处理：

1. **点击单个消息条目**
   - 调用 `handleMentionClick()` 或 `handleEyeRemindClick()`
   - 消息被标记为已读
   - 红点更新

2. **点击"全部已读"按钮**
   - 调用 `markAllAsRead()`
   - 所有当前标签的消息被标记为已读
   - 显示"所有消息已标记为已读"提示
   - 红点消失

3. **点击"清空"按钮**
   - 调用 `clearCurrentTabNotifications()`
   - 清空当前标签的所有消息
   - 显示"消息已清空"提示

## 相关方法

| 方法 | 功能 | 触发条件 |
|------|------|---------|
| `toggleNoticePanel()` | 打开/关闭面板 | 点击通知图标 |
| `handleMentionClick()` | 处理@消息点击 | 点击单个@消息 |
| `handleEyeRemindClick()` | 处理插眼提醒点击 | 点击单个插眼提醒 |
| `markAllAsRead()` | 标记所有消息为已读 | 点击"全部已读"按钮 |
| `clearCurrentTabNotifications()` | 清空当前标签消息 | 点击"清空"按钮 |

## 用户体验改进

### 优点
1. 用户有更多的控制权
2. 不会意外标记消息为已读
3. 可以先查看消息列表再决定是否标记为已读
4. 更符合常见的通知面板交互模式

### 注意事项
1. 红点会一直显示，直到用户主动标记消息为已读
2. 用户需要主动点击"全部已读"或单个消息来处理消息
3. 关闭面板不会改变消息的已读状态

## 测试场景

### 场景 1：打开面板不自动标记为已读
1. 有未读消息，红点显示
2. 点击通知图标打开面板
3. **预期**：面板打开，红点仍然显示，没有"已标记为已读"提示

### 场景 2：点击单个消息标记为已读
1. 打开面板，查看消息列表
2. 点击单个消息条目
3. **预期**：消息被标记为已读，显示完整信息

### 场景 3：点击"全部已读"按钮
1. 打开面板，有多条未读消息
2. 点击"全部已读"按钮
3. **预期**：所有消息标记为已读，显示"所有消息已标记为已读"提示，红点消失

### 场景 4：关闭面板不改变状态
1. 打开面板，查看消息
2. 关闭面板（不点击任何按钮）
3. **预期**：消息状态不变，红点仍然显示

## 相关文件

- `nuxt_campus_example-master/layouts/myheader.vue` - 主要实现文件
- `nuxt_campus_example-master/api/eye.js` - API 方法定义
- `nuxt_campus_example-master/api/mention.js` - 提及 API 方法定义

## 修改统计

| 项目 | 数量 |
|------|------|
| 修改的文件 | 1 |
| 删除的代码行 | 4 |
| 新增的代码行 | 0 |
| 净变化 | -4 |

---

**修改日期**：2026-02-20  
**修改人员**：Kiro AI Assistant  
**验证状态**：✅ 已验证
