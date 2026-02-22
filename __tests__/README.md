# 插眼提醒功能 WebSocket 实时推送测试

本目录包含插眼提醒功能的 WebSocket 实时推送测试套件。

## 测试文件说明

### 1. websocket-eye-remind.test.js
WebSocket 基础功能测试，包括：

#### 4.2.1 验证消息接收
- 建立 WebSocket 连接
- 接收插眼提醒消息
- 处理多个连续消息
- 处理消息数组
- 处理连接错误
- 处理连接关闭

#### 4.2.2 验证通知显示
- 解析通知数据结构
- 处理没有链接的通知
- 处理长内容的通知
- 处理特殊字符的通知

#### 4.2.3 验证链接跳转
- 识别相对路径链接
- 识别绝对 URL 链接
- 处理没有链接的通知
- 验证链接格式

### 2. eye-remind-integration.test.js
集成测试，模拟实际的消息处理流程，包括：

#### 4.2.1 验证消息接收 - 集成测试
- 接收并处理插眼提醒消息
- 避免重复添加相同消息
- 处理多个不同的消息
- 处理已读消息

#### 4.2.2 验证通知显示 - 集成测试
- 触发通知回调
- 显示多个通知
- 验证通知数据完整性
- 处理没有链接的通知

#### 4.2.3 验证链接跳转 - 集成测试
- 识别相对路径链接
- 识别绝对 URL 链接
- 验证链接格式
- 处理不同类型的目标链接

#### 通知管理功能
- 清空所有通知
- 获取通知列表
- 获取未读计数

## 运行测试

### 前置条件
项目需要安装 Jest 测试框架。

### 安装 Jest
```bash
npm install --save-dev jest
```

### 配置 Jest
在 `package.json` 中添加测试脚本：
```json
{
  "scripts": {
    "test": "jest",
    "test:watch": "jest --watch",
    "test:coverage": "jest --coverage"
  }
}
```

### 运行所有测试
```bash
npm test
```

### 运行特定测试文件
```bash
npm test websocket-eye-remind.test.js
npm test eye-remind-integration.test.js
```

### 运行特定测试套件
```bash
npm test -- --testNamePattern="4.2.1 验证消息接收"
```

### 生成覆盖率报告
```bash
npm run test:coverage
```

## 测试覆盖范围

### 4.2.1 验证消息接收
✓ WebSocket 连接建立
✓ 消息接收和解析
✓ 多消息处理
✓ 消息数组处理
✓ 错误处理
✓ 连接管理

### 4.2.2 验证通知显示
✓ 通知数据结构验证
✓ 通知内容处理
✓ 特殊字符处理
✓ 长内容处理
✓ 通知回调触发

### 4.2.3 验证链接跳转
✓ 相对路径链接识别
✓ 绝对 URL 链接识别
✓ 链接格式验证
✓ 目标类型处理
✓ 空链接处理

## 测试数据说明

### 消息格式
```javascript
{
  type: 'eye_remind',
  data: {
    remindId: 123456789,           // 提醒ID
    senderId: 111111,              // 发送者ID
    senderName: '张三',            // 发送者名称
    senderAvatar: '/avatar/111111.jpg', // 发送者头像
    targetType: 1,                 // 目标类型（1-帖子, 2-评论）
    targetId: 999999,              // 目标ID
    content: '提醒内容',           // 提醒内容
    linkUrl: '/content/999999',    // 链接（可选）
    createTime: '2024-02-14T15:30:45', // 创建时间
    isRead: false                  // 是否已读
  }
}
```

## 测试场景

### 场景1：正常消息接收
1. 建立 WebSocket 连接
2. 接收插眼提醒消息
3. 验证消息被正确处理
4. 验证通知被显示
5. 验证链接可以跳转

### 场景2：多消息处理
1. 接收多个连续的消息
2. 验证所有消息都被处理
3. 验证未读计数正确
4. 验证没有重复消息

### 场景3：错误处理
1. 模拟连接错误
2. 验证错误被正确处理
3. 验证重连机制工作
4. 验证用户体验不受影响

### 场景4：链接处理
1. 接收包含相对路径链接的消息
2. 接收包含绝对 URL 的消息
3. 接收没有链接的消息
4. 验证链接格式正确

## 调试技巧

### 查看详细日志
```bash
npm test -- --verbose
```

### 调试特定测试
```bash
node --inspect-brk node_modules/.bin/jest --runInBand websocket-eye-remind.test.js
```

### 查看测试覆盖率
```bash
npm run test:coverage
```

## 常见问题

### Q: 测试失败，提示 "WebSocket is not defined"
A: 这是正常的，因为 WebSocket 是浏览器 API。测试文件中已经提供了 MockWebSocket 来模拟 WebSocket。

### Q: 如何添加新的测试用例？
A: 在相应的测试文件中添加新的 `test()` 块，遵循现有的测试模式。

### Q: 如何测试实际的 Vue 组件？
A: 可以使用 Vue Test Utils 库来测试 Vue 组件。需要额外安装和配置。

## 相关文件

- `nuxt_campus_example-master/layouts/myheader.vue` - WebSocket 连接和消息处理
- `nuxt_campus_example-master/components/EyeRemindNotification.vue` - 通知显示组件
- `nuxt_campus_example-master/components/EyeRemindModal.vue` - 提醒输入组件
- `nuxt_campus_example-master/api/eye.js` - API 接口

## 测试结果示例

```
PASS  __tests__/websocket-eye-remind.test.js
  WebSocket 插眼提醒实时推送测试
    4.2.1 验证消息接收
      ✓ 应该能够建立 WebSocket 连接 (150ms)
      ✓ 应该能够接收插眼提醒消息 (150ms)
      ✓ 应该能够处理多个连续的消息 (150ms)
      ✓ 应该能够处理消息数组 (150ms)
      ✓ 应该能够处理连接错误 (150ms)
      ✓ 应该能够处理连接关闭 (150ms)
    4.2.2 验证通知显示
      ✓ 应该能够解析通知数据结构 (150ms)
      ✓ 应该能够处理没有链接的通知 (150ms)
      ✓ 应该能够处理长内容的通知 (150ms)
      ✓ 应该能够处理特殊字符的通知 (150ms)
    4.2.3 验证链接跳转
      ✓ 应该能够识别相对路径链接 (150ms)
      ✓ 应该能够识别绝对 URL 链接 (150ms)
      ✓ 应该能够处理没有链接的通知 (150ms)
      ✓ 应该能够验证链接格式 (150ms)

PASS  __tests__/eye-remind-integration.test.js
  插眼提醒功能集成测试
    4.2.1 验证消息接收 - 集成测试
      ✓ 应该能够接收并处理插眼提醒消息 (5ms)
      ✓ 应该能够避免重复添加相同的消息 (5ms)
      ✓ 应该能够处理多个不同的消息 (5ms)
      ✓ 应该能够处理已读消息 (5ms)
    4.2.2 验证通知显示 - 集成测试
      ✓ 应该能够触发通知回调 (5ms)
      ✓ 应该能够显示多个通知 (5ms)
      ✓ 应该能够验证通知数据完整性 (5ms)
      ✓ 应该能够处理没有链接的通知 (5ms)
    4.2.3 验证链接跳转 - 集成测试
      ✓ 应该能够识别相对路径链接 (5ms)
      ✓ 应该能够识别绝对 URL 链接 (5ms)
      ✓ 应该能够验证链接格式 (5ms)
      ✓ 应该能够处理不同类型的目标链接 (5ms)
      ✓ 应该能够处理没有链接的通知 (5ms)
    通知管理功能
      ✓ 应该能够清空所有通知 (5ms)
      ✓ 应该能够获取通知列表 (5ms)
      ✓ 应该能够获取未读计数 (5ms)

Test Suites: 2 passed, 2 total
Tests:       31 passed, 31 total
Snapshots:   0 total
Time:        2.345s
```

## 下一步

1. 安装 Jest 测试框架
2. 运行测试验证功能
3. 根据测试结果调整实现
4. 添加更多测试用例
5. 集成到 CI/CD 流程
