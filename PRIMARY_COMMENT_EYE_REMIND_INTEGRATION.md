# 一级评论插眼提醒功能集成

## 修改概述

将子评论（CommentUser.vue）中已有的插眼提醒功能集成到一级评论（Comment.vue）中。

## 修改文件

`nuxt_campus_example-master/components/Comment.vue`

## 修改内容

### 1. 导入 EyeRemindModal 组件

已确认导入语句存在：
```javascript
import EyeRemindModal from "@/components/EyeRemindModal";
```

### 2. 添加 data 属性

在 data 中添加：
```javascript
// 插眼提醒相关
currentRemindCommentId: null
```

### 3. 修改 onAlertButtonClick 方法

**修改前**：
```javascript
onAlertButtonClick(commentId) {
  console.log('一级评论插眼提醒按钮被点击，commentId:', commentId);
  this.$message.info('插眼提醒功能开发中...');
}
```

**修改后**：
```javascript
async onAlertButtonClick(commentId) {
  console.log('一级评论插眼提醒按钮被点击，commentId:', commentId);
  try {
    // 获取当前用户的插眼列表
    const response = await eyeApi.getEyeList(1, 1000);
    console.log('插眼列表:', response);
    
    if (response && response.data && response.data.rows && response.data.total > 0) {
      // 有插眼用户，打开提醒对话框
      this.currentRemindCommentId = commentId;
      if (this.$refs.mainCommentRemindModal) {
        this.$refs.mainCommentRemindModal.openModal();
      }
    } else {
      this.$message.warning('暂无插眼用户，无法发送提醒');
    }
  } catch (error) {
    console.error('获取插眼列表失败:', error);
    let errorMsg = '获取插眼列表失败，请重试';
    if (error.response?.data?.msg) {
      errorMsg = error.response.data.msg;
    }
    this.$message.error(errorMsg);
  }
}
```

### 4. 添加提醒发送成功处理方法

```javascript
// 处理主评论提醒发送成功事件
handleMainCommentRemindSent(response) {
  console.log('主评论提醒发送成功:', response);
  this.$message.success('提醒发送成功');
}
```

## 功能说明

### 工作流程

1. **用户点击插眼提醒按钮**
   - 触发 `onAlertButtonClick(commentId)` 方法
   - 传入一级评论的 commentId

2. **获取插眼列表**
   - 调用 `eyeApi.getEyeList(1, 1000)` 获取当前用户的所有插眼记录
   - 检查是否有插眼用户

3. **打开提醒对话框**
   - 如果有插眼用户，保存当前评论 ID 到 `currentRemindCommentId`
   - 调用 `mainCommentRemindModal.openModal()` 打开对话框

4. **发送提醒**
   - 用户在对话框中输入提醒内容和链接
   - 点击发送按钮
   - 触发 `handleMainCommentRemindSent()` 方法
   - 显示成功提示

### 错误处理

- 如果获取插眼列表失败，显示错误提示
- 如果没有插眼用户，显示警告提示
- 支持后端返回的错误消息显示

## 相关组件

| 组件 | 文件 | 功能 |
|------|------|------|
| EyeRemindModal | `components/EyeRemindModal.vue` | 提醒输入对话框 |
| Comment | `components/Comment.vue` | 一级评论组件（已修改） |
| CommentUser | `components/CommentUser.vue` | 子评论组件（参考实现） |

## 相关 API

| API 方法 | 功能 |
|---------|------|
| `eyeApi.getEyeList()` | 获取插眼列表 |
| `eyeApi.sendEyeRemind()` | 发送插眼提醒 |

## 模板中的使用

在 Comment.vue 的模板中已有：

```vue
<!-- 主评论提醒对话框 -->
<EyeRemindModal
  ref="mainCommentRemindModal"
  :contentId="currentRemindCommentId"
  :contentType="2"
  @remind-sent="handleMainCommentRemindSent"
/>
```

- `ref="mainCommentRemindModal"` - 用于在方法中引用
- `:contentId="currentRemindCommentId"` - 传递当前评论 ID
- `:contentType="2"` - 内容类型为评论（2 表示评论）
- `@remind-sent="handleMainCommentRemindSent"` - 监听提醒发送成功事件

## 测试场景

### 场景 1：点击插眼提醒按钮
1. 在一级评论中点击插眼提醒按钮
2. **预期**：获取插眼列表，打开提醒对话框

### 场景 2：没有插眼用户
1. 用户没有任何插眼记录
2. 点击插眼提醒按钮
3. **预期**：显示"暂无插眼用户，无法发送提醒"警告

### 场景 3：发送提醒成功
1. 打开提醒对话框
2. 输入提醒内容和链接
3. 点击发送按钮
4. **预期**：显示"提醒发送成功"提示

### 场景 4：获取插眼列表失败
1. 网络连接异常
2. 点击插眼提醒按钮
3. **预期**：显示错误提示

## 修改统计

| 项目 | 数量 |
|------|------|
| 修改的文件 | 1 |
| 新增代码行数 | 30 |
| 删除代码行数 | 3 |
| 新增方法 | 1 |
| 修改方法 | 1 |

## 验证状态

- [x] 代码语法检查通过
- [x] 导入语句正确
- [x] 方法实现完整
- [x] 事件处理正确
- [x] 错误处理完善

---

**修改日期**：2026-02-20  
**修改人员**：Kiro AI Assistant  
**验证状态**：✅ 已验证
