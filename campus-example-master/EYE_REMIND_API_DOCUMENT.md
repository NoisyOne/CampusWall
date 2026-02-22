# 插眼提醒功能API对接文档

## 1. 功能概述

插眼提醒功能允许用户在自己发布的评论或帖子中发送提醒消息给所有插眼过该内容的用户，实现内容更新通知和互动提醒。

## 2. 接口列表

### 2.1 发送插眼提醒

**接口名称**: `sendEyeRemind`

**请求方式**: POST

**请求路径**: `/eye/remind/send`

**功能描述**: 用户发送插眼提醒消息给所有关注该内容的用户

### 2.2 获取未读提醒数量

**接口名称**: `getUnreadEyeRemindCount`

**请求方式**: GET

**请求路径**: `/eye/remind/unreadCount`

**功能描述**: 获取用户未读的插眼提醒数量

### 2.3 获取提醒列表

**接口名称**: `getEyeRemindList`

**请求方式**: GET

**请求路径**: `/eye/remind/list`

**功能描述**: 获取用户的插眼提醒列表

### 2.4 标记提醒为已读

**接口名称**: `markEyeRemindAsRead`

**请求方式**: PUT

**请求路径**: `/eye/remind/read`

**功能描述**: 标记单个插眼提醒为已读

### 2.5 标记所有提醒为已读

**接口名称**: `markAllEyeRemindsAsRead`

**请求方式**: PUT

**请求路径**: `/eye/remind/readAll`

**功能描述**: 标记用户所有插眼提醒为已读

### 2.6 清除所有提醒

**接口名称**: `clearAllEyeReminds`

**请求方式**: DELETE

**请求路径**: `/eye/remind/clearAll`

**功能描述**: 清除用户所有的插眼提醒

---

## 3. 详细接口说明

### 3.1 sendEyeRemind - 发送插眼提醒

#### 请求参数 (Request Body)

```json
{
  "senderId": 123456,
  "senderName": "用户名",
  "targetType": 2,
  "targetId": 789012,
  "content": "有新的后续内容可以查看啦！",
  "linkUrl": "https://example.com/content/detail/123",
  "senderAvatar": "https://example.com/avatar/user123.jpg"
}
```

#### 参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| senderId | Long | 是 | 发送者用户ID |
| senderName | String | 是 | 发送者用户名/昵称 |
| targetType | Integer | 是 | 目标类型：1-帖子 2-评论 |
| targetId | Long | 是 | 目标内容ID（帖子ID或评论ID） |
| content | String | 是 | 提醒消息内容（最大500字符） |
| linkUrl | String | 否 | 后续内容链接地址 |
| senderAvatar | String | 否 | 发送者头像URL |

#### 响应格式 (Response)

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "remindId": 123456789,
    "senderId": 123456,
    "senderName": "用户名",
    "senderAvatar": "https://example.com/avatar/user123.jpg",
    "targetType": 2,
    "targetId": 789012,
    "content": "有新的后续内容可以查看啦！",
    "linkUrl": "https://example.com/content/detail/123",
    "createTime": "2024-02-14T15:30:45",
    "targetTitle": "评论提醒",
    "targetContent": "这是原始评论内容..."
  }
}
```

#### 响应参数说明

| 参数名 | 类型 | 说明 |
|--------|------|------|
| remindId | Long | 提醒记录ID |
| senderId | Long | 发送者ID |
| senderName | String | 发送者姓名 |
| senderAvatar | String | 发送者头像 |
| targetType | Integer | 目标类型 |
| targetId | Long | 目标ID |
| content | String | 提醒内容 |
| linkUrl | String | 链接地址 |
| createTime | String | 创建时间 |
| targetTitle | String | 目标标题（帖子提醒/评论提醒） |
| targetContent | String | 目标内容摘要 |

#### 错误响应示例

```json
{
  "code": 500,
  "msg": "无权限发送插眼提醒"
}
```

常见错误码：
- 400: 参数校验失败
- 500: 业务逻辑错误（无权限、未找到插眼用户等）

### 3.2 getUnreadEyeRemindCount - 获取未读提醒数量

#### 请求参数

```
GET /eye/remind/unreadCount?userId=123456
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

#### 响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "count": 5
  }
}
```

### 3.3 getEyeRemindList - 获取提醒列表

#### 请求参数

```
GET /eye/remind/list?userId=123456
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

#### 响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "remindId": 123456789,
      "senderId": 123456,
      "senderName": "用户名",
      "senderAvatar": "https://example.com/avatar/user123.jpg",
      "receiverId": 789012,
      "targetType": 2,
      "targetId": 345678,
      "content": "有新的后续内容可以查看啦！",
      "linkUrl": "https://example.com/content/detail/123",
      "isRead": 0,
      "createTime": "2024-02-14T15:30:45",
      "targetTitle": "评论提醒"
    }
  ]
}
```

### 3.4 markEyeRemindAsRead - 标记提醒为已读

#### 请求参数

```
PUT /eye/remind/read?remindId=123456789
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| remindId | Long | 是 | 提醒ID |

#### 响应格式

```json
{
  "code": 200,
  "msg": "插眼提醒已标记为已读"
}
```

### 3.5 markAllEyeRemindsAsRead - 标记所有提醒为已读

#### 请求参数

```
PUT /eye/remind/readAll?userId=123456
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

#### 响应格式

```json
{
  "code": 200,
  "msg": "所有插眼提醒已标记为已读"
}
```

### 3.6 clearAllEyeReminds - 清除所有提醒

#### 请求参数

```
DELETE /eye/remind/clearAll?userId=123456
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

#### 响应格式

```json
{
  "code": 200,
  "msg": "所有插眼提醒已清除"
}
```

---

## 4. WebSocket实时推送

### 4.1 消息格式

当有插眼提醒时，系统会通过WebSocket向目标用户推送实时消息：

```json
{
  "type": "eye_remind",
  "data": {
    "remindId": 123456789,
    "senderId": 123456,
    "senderName": "用户名",
    "senderAvatar": "https://example.com/avatar/user123.jpg",
    "targetType": 2,
    "targetId": 789012,
    "content": "有新的后续内容可以查看啦！",
    "linkUrl": "https://example.com/content/detail/123",
    "createTime": "2024-02-14T15:30:45"
  }
}
```

### 4.2 WebSocket连接地址

```
ws://服务器地址/ws/{userId}
```

用户需要在登录后建立WebSocket连接以接收实时提醒。

---

## 5. 权限控制

### 5.1 发送权限验证规则

1. **帖子提醒**: 只有帖子发布者可以发送提醒
2. **评论提醒**: 只有评论发布者可以发送提醒
3. **自我提醒**: 不允许向自己发送提醒消息

### 5.2 数据访问权限

- 用户只能查询自己收到的提醒
- 用户只能发送自己内容的提醒

---

## 6. 前端集成建议

### 6.1 按钮触发时机

在用户评论详情页面或帖子详情页面，当满足以下条件时显示提醒按钮：
- 当前用户是该评论/帖子的发布者
- 该内容存在插眼记录

### 6.2 用户界面建议

```html
<!-- 提醒按钮示例 -->
<button @click="showRemindModal" v-if="isOwner && hasEyeUsers">
  📢 发送插眼提醒
</button>

<!-- 提醒模态框 -->
<modal v-if="remindModalVisible">
  <input v-model="remindContent" placeholder="请输入提醒内容" maxlength="500"/>
  <input v-model="linkUrl" placeholder="可选：输入后续内容链接"/>
  <button @click="sendRemind">发送提醒</button>
</modal>
```

### 6.3 JavaScript调用示例

```javascript
// 发送插眼提醒
async function sendEyeRemind(targetType, targetId, content, linkUrl) {
  try {
    const requestData = {
      senderId: currentUser.id,
      senderName: currentUser.name,
      targetType: targetType,  // 1-帖子, 2-评论
      targetId: targetId,
      content: content,
      linkUrl: linkUrl,
      senderAvatar: currentUser.avatar
    };
    
    const response = await axios.post('/eye/remind/send', requestData);
    
    if (response.data.code === 200) {
      // 提醒发送成功
      showMessage('提醒发送成功！');
      // 关闭模态框
      closeRemindModal();
    } else {
      // 处理错误
      showError(response.data.msg);
    }
  } catch (error) {
    console.error('发送提醒失败:', error);
    showError('网络错误，请稍后重试');
  }
}

// 获取未读提醒数量
async function getUnreadCount() {
  try {
    const response = await axios.get(`/eye/remind/unreadCount?userId=${currentUser.id}`);
    if (response.data.code === 200) {
      return response.data.data.count;
    }
    return 0;
  } catch (error) {
    console.error('获取未读数量失败:', error);
    return 0;
  }
}

// 获取提醒列表
async function getRemindList() {
  try {
    const response = await axios.get(`/eye/remind/list?userId=${currentUser.id}`);
    if (response.data.code === 200) {
      return response.data.data;
    }
    return [];
  } catch (error) {
    console.error('获取提醒列表失败:', error);
    return [];
  }
}

// 标记提醒为已读
async function markAsRead(remindId) {
  try {
    const response = await axios.put(`/eye/remind/read?remindId=${remindId}`);
    return response.data.code === 200;
  } catch (error) {
    console.error('标记已读失败:', error);
    return false;
  }
}

// 标记所有提醒为已读
async function markAllAsRead() {
  try {
    const response = await axios.put(`/eye/remind/readAll?userId=${currentUser.id}`);
    return response.data.code === 200;
  } catch (error) {
    console.error('标记全部已读失败:', error);
    return false;
  }
}

// 清除所有提醒
async function clearAllReminds() {
  try {
    const response = await axios.delete(`/eye/remind/clearAll?userId=${currentUser.id}`);
    return response.data.code === 200;
  } catch (error) {
    console.error('清除提醒失败:', error);
    return false;
  }
}

// 处理WebSocket消息
function handleWebSocketMessage(message) {
  const data = JSON.parse(message);
  if (data.type === 'eye_remind') {
    // 显示提醒通知
    showNotification(data.data);
    // 更新未读数量
    updateUnreadCount();
  }
}
```

---

## 7. 测试用例

### 7.1 正常流程测试

1. 用户A发布评论
2. 用户B插眼该评论
3. 用户A点击提醒按钮，输入内容"新内容来了！"
4. 用户B收到实时提醒通知
5. 数据库记录提醒信息

### 7.2 异常情况测试

1. 非内容发布者尝试发送提醒 → 应返回权限错误
2. 没有插眼用户的提醒 → 应返回找不到用户错误
3. 输入超长内容 → 应被参数校验拦截
4. 网络断开时发送提醒 → 应有适当错误提示

---

## 8. 性能考虑

### 8.1 批量推送优化

- 单次提醒最多推送100个用户
- 超过数量限制时分批处理
- WebSocket连接失败时记录日志但不影响主流程

### 8.2 数据库索引建议

```sql
-- 建议添加的索引
ALTER TABLE campus_eye_remind ADD INDEX idx_sender_id (sender_id);
ALTER TABLE campus_eye_remind ADD INDEX idx_target (target_type, target_id);
ALTER TABLE campus_eye_remind ADD INDEX idx_create_time (create_time);
```

---

## 9. 版本信息

- **API版本**: v1.0
- **文档版本**: 1.0
- **最后更新**: 2024-02-14
- **兼容性**: 向后兼容

---

## 10. 技术支持

如有对接问题，请联系：
- 后端负责人: [待填写]
- 前端负责人: [待填写]
- 文档维护: Lingma AI Assistant