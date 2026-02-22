# 双向同步删除功能对接文档

## 功能概述
实现插眼与评论的双向同步删除：
1. 从插眼删除评论时，同时删除评论区的评论
2. 从评论区删除带插眼的评论时，同时删除对应的插眼记录

## API变更说明

### 1. 插眼取消接口（无变更）
**接口**: `DELETE /campus/eye/cancel`
**参数**: 
- targetType: 目标类型（1=帖子，2=评论）
- targetId: 目标ID

**响应**: 
```json
{
  "code": 200,
  "msg": "取消插眼成功",
  "data": null
}
```

**副作用**: 当targetType=2时，会同时将对应的评论进行软删除

### 2. 评论删除接口（新增同步删除功能）
**接口**: `DELETE /campus/comment/{commentId}`
**说明**: 删除自己的评论时，会同时删除该评论对应的所有插眼记录

**响应**: 
```json
{
  "code": 200,
  "msg": "删除成功",
  "data": null
}
```

**副作用**: 会同时将该评论相关的所有插眼记录标记为已取消

## 前端集成指南

### 1. 插眼列表页面更新

当用户在插眼列表中删除某个评论的插眼时：

```javascript
// 删除插眼并同步删除评论
async function deleteEyeAndComment(eyeRecord) {
  try {
    // 调用取消插眼接口
    await this.$http.delete('/campus/eye/cancel', {
      params: {
        targetType: eyeRecord.targetType,
        targetId: eyeRecord.targetId
      }
    });
    
    // 前端更新：从列表中移除该插眼
    this.eyeList = this.eyeList.filter(item => item.eyeId !== eyeRecord.eyeId);
    
    this.$message.success('删除成功');
    
    // 如果是评论类型的插眼，提示用户评论也会被删除
    if (eyeRecord.targetType === 2) {
      this.$message.info('该评论已从评论区同步删除');
    }
  } catch (error) {
    this.$message.error('删除失败：' + error.message);
  }
}
```

### 2. 评论列表页面更新

当用户在评论区删除自己的评论时：

```javascript
// 删除评论并同步删除插眼
async function deleteCommentAndEyes(comment) {
  try {
    await this.$confirm('确定要删除这条评论吗？相关的插眼记录也会被同步删除', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    // 调用删除评论接口
    await this.$http.delete(`/campus/comment/${comment.commentId}`);
    
    // 前端更新：从列表中移除该评论
    this.comments = this.comments.filter(item => item.commentId !== comment.commentId);
    
    this.$message.success('评论删除成功，相关插眼已同步删除');
  } catch (error) {
    if (error !== 'cancel') {
      this.$message.error('删除失败：' + error.message);
    }
  }
}
```

### 3. 数据状态同步

建议在以下场景中刷新相关数据：

```javascript
// 页面激活时刷新数据
activated() {
  this.refreshEyeList();
  this.refreshCommentList();
},

// 或者使用轮询机制
mounted() {
  this.pollingTimer = setInterval(() => {
    this.refreshEyeList();
    this.refreshCommentList();
  }, 30000); // 30秒刷新一次
},

beforeDestroy() {
  if (this.pollingTimer) {
    clearInterval(this.pollingTimer);
  }
}
```

## 注意事项

### 1. 权限控制
- 只能删除自己发布的评论
- 只能取消自己的插眼记录
- 管理员可能有额外的删除权限

### 2. 数据一致性
- 删除操作使用事务保证数据一致性
- 即使同步删除失败，主操作仍会成功
- 系统会记录相关日志便于排查问题

### 3. 用户体验
- 建议在UI上明确提示用户删除操作的影响范围
- 提供撤销功能（如果业务需要）
- 考虑添加删除确认对话框

### 4. 错误处理
```javascript
// 统一的错误处理
function handleError(error, operation) {
  if (error.response) {
    const { status, data } = error.response;
    switch (status) {
      case 401:
        this.$message.error('请先登录');
        this.$router.push('/login');
        break;
      case 403:
        this.$message.error('没有权限执行此操作');
        break;
      case 404:
        this.$message.error('数据不存在');
        break;
      default:
        this.$message.error(data.msg || `${operation}失败`);
    }
  } else {
    this.$message.error(`${operation}时网络错误`);
  }
}
```

## 测试用例

### 1. 正常流程测试
```
前置条件：用户A对评论B有插眼记录
测试步骤：
1. 用户A在插眼列表中删除对评论B的插眼
2. 验证：评论B在评论区被软删除（del_flag=1）
3. 验证：插眼记录被标记为已取消（is_cancel=1）

预期结果：两个操作都成功执行
```

### 2. 反向流程测试
```
前置条件：评论C有用户D的插眼记录
测试步骤：
1. 用户D在评论区删除评论C
2. 验证：评论C被软删除（del_flag=1）
3. 验证：对应的插眼记录被标记为已取消（is_cancel=1）

预期结果：两个操作都成功执行
```

### 3. 异常情况测试
```
测试场景：
- 删除不存在的评论
- 删除他人评论
- 网络异常情况
- 并发删除操作

预期结果：系统能够正确处理各种异常情况
```

## 性能优化建议

1. **批量操作**: 对于大量数据的删除，考虑提供批量删除接口
2. **异步处理**: 对于耗时的同步删除操作，可以考虑异步处理
3. **缓存更新**: 删除后及时更新相关缓存数据
4. **数据库索引**: 确保target_type和target_id字段有合适的索引

---
*文档版本：1.0*
*最后更新：2024年1月15日*