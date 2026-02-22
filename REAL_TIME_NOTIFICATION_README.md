# 实时消息通知功能实现说明

## 功能概述

本项目实现了完整的实时消息通知功能，包括：

1. **消息分类**：支持@消息、评论消息、私信消息三种类型
2. **用户上线通知**：用户登录后自动通知服务器上线状态
3. **实时消息接收**：通过WebSocket和轮询双重保障实时接收消息
4. **桌面通知**：支持浏览器桌面通知
5. **离线消息处理**：用户离线时消息保存到数据库，上线后自动加载

## 主要功能

### 1. 消息分类显示

通知面板现在支持三种消息类型：
- **@消息**：用户被@时的通知
- **评论消息**：用户内容被评论时的通知（预留）
- **私信消息**：用户收到私信时的通知（预留）

每种消息类型都有独立的未读数量显示和清空功能。

### 2. 用户上线通知

用户登录成功后：
1. 自动建立WebSocket连接
2. 调用后端API通知用户上线状态
3. 从数据库加载离线期间的消息
4. 开始实时消息监听

### 3. 实时消息接收

#### WebSocket方式（主要）
- 建立持久连接
- 实时接收服务器推送的消息
- 自动重连机制（最多5次重试）

#### 轮询方式（备用）
- 每30秒检查一次新消息
- 作为WebSocket的备用方案
- 确保消息不丢失

### 4. 桌面通知

- 支持浏览器桌面通知
- 自动请求通知权限
- 显示消息类型和内容预览

## 技术实现

### 前端组件修改

#### 1. myheader.vue
- 添加消息分类标签
- 实现WebSocket连接管理
- 添加轮询检查机制
- 支持桌面通知

#### 2. api/mention.js
- 添加用户上线/离线通知接口
- 添加获取用户在线状态接口
- 预留评论和私信消息接口

### 后端接口需求

#### 用户状态管理
```java
// 用户上线通知
POST /api/mention/online
{
  "userId": "用户ID"
}

// 用户离线通知  
POST /api/mention/offline
{
  "userId": "用户ID"
}

// 获取用户在线状态
GET /api/mention/status/{userId}
```

#### WebSocket支持
```java
// WebSocket端点
@ServerEndpoint("/ws")
public class WebSocketHandler {
    
    // 用户连接时
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        // 处理用户连接
    }
    
    // 接收消息时
    @OnMessage
    public void onMessage(String message, Session session) {
        // 处理接收到的消息
    }
    
    // 用户断开时
    @OnClose
    public void onClose(Session session) {
        // 处理用户断开
    }
}
```

## 使用流程

### 1. 用户登录
1. 用户输入用户名密码登录
2. 获取用户信息成功后，自动初始化在线状态
3. 建立WebSocket连接
4. 发送上线通知到服务器
5. 开始实时消息监听

### 2. 接收@消息
1. 其他用户@当前用户
2. 后端保存@消息到数据库
3. 检查目标用户是否在线
4. 在线：通过WebSocket实时推送
5. 离线：用户上线后从数据库加载

### 3. 消息显示
1. 实时接收消息后更新未读数量
2. 通知图标变为红色
3. 显示桌面通知（如果用户允许）
4. 点击通知图标查看详细消息列表

## 配置说明

### WebSocket配置
```javascript
// 在 myheader.vue 中修改WebSocket服务器地址
const wsUrl = `ws://${window.location.hostname}:8080/ws?userId=${this.userName}`;
```

### 轮询配置
```javascript
// 修改轮询间隔（默认30秒）
this.pollTimer = setInterval(() => {
  this.checkNewMessages();
}, 30000); // 30秒
```

### 重连配置
```javascript
// 修改最大重连次数（默认5次）
maxReconnectAttempts: 5
```

## 注意事项

1. **WebSocket服务器**：需要后端实现WebSocket支持
2. **数据库设计**：需要设计消息存储表结构
3. **用户状态管理**：需要维护用户在线状态
4. **消息去重**：避免重复发送相同消息
5. **性能优化**：大量用户在线时的性能考虑

## 扩展功能

### 已预留的接口
- 评论消息接口
- 私信消息接口
- 消息已读状态管理
- 消息删除功能

### 可扩展功能
- 消息推送（Push Notification）
- 消息声音提醒
- 消息过滤和搜索
- 消息导出功能
- 消息统计和分析





