# 我的评论列表 API 文档

## 接口概述
提供用户查询自己发表的所有评论列表的功能，包括一级评论和子评论，支持分页查询。

## 接口详情

### 获取我的评论列表
- **接口名称**: `getMyCommentList`
- **URL**: `/campus/myComments`
- **Method**: `GET`
- **权限要求**: 需要登录认证
- **所在类**: `CommentInfoController`

### 请求参数
| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页大小，最大100 |

### 请求示例
```
GET /campus/myComments?pageNum=1&pageSize=10
Headers: {
  "Authorization": "Bearer your_jwt_token_here"
}
```

### 响应格式
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "commentId": 123456789,
        "parentId": 0,
        "oneLevelId": 0,
        "contentId": 987654321,
        "commentContent": "这是我的评论内容",
        "createTime": "2026-02-14 14:00:00",
        "toUserId": null,
        "toUserNickname": null,
        "postAuthorNickname": "帖子作者昵称",
        "postContentSummary": "帖子内容摘要...",
        "postImageUrl": "https://example.com/image.jpg",
        "parentCommentContent": "父评论内容", // 子评论特有字段
        "parentCommentAuthorNickname": "父评论作者昵称", // 子评论特有字段
        "commentType": 1,
        "isRootComment": true
      }
    ],
    "total": 25,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 3
  }
}
```

### 返回字段说明

#### 基础评论信息
- `commentId`: 评论ID（主键）
- `parentId`: 父评论ID（0表示一级评论）
- `oneLevelId`: 一级评论ID（如果是子评论）
- `contentId`: 关联的帖子ID
- `commentContent`: 评论内容
- `createTime`: 评论发布时间
- `toUserId`: 回复的目标用户ID（如果是回复他人）
- `toUserNickname`: 回复的目标用户昵称

#### 帖子相关信息
- `postAuthorNickname`: 帖子发布者昵称
- `postContentSummary`: 帖子内容摘要（前20个字符）
- `postImageUrl`: 帖子预览图片URL（第一张图片）

#### 父评论相关信息（子评论特有）
- `parentCommentContent`: 父评论内容（仅当parentId > 0时返回）
- `parentCommentAuthorNickname`: 父评论作者昵称（仅当parentId > 0时返回）

#### 评论类型标识
- `commentType`: 评论类型
  - 1: 帖子的一级评论
  - 2: 帖子的子评论
  - 3: 其他评论的回复
- `isRootComment`: 是否为一级评论（true/false）

### 错误响应
```json
{
  "code": 500,
  "msg": "获取我的评论列表失败：具体错误信息"
}
```

## 前端对接示例

### JavaScript/Axios 示例
```javascript
// 方法名：getMyCommentList
async function getMyCommentList(pageNum = 1, pageSize = 10) {
  try {
    const response = await axios.get('/campus/myComments', {
      params: {
        pageNum: pageNum,
        pageSize: pageSize
      },
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('token')
      }
    });
    
    if (response.data.code === 200) {
      return response.data.data;
    } else {
      throw new Error(response.data.msg);
    }
  } catch (error) {
    console.error('获取我的评论列表失败:', error);
    throw error;
  }
}

// 使用示例 - 处理父评论内容显示
getMyCommentList(1, 10).then(data => {
  console.log('我的评论总数:', data.total);
  data.records.forEach(comment => {
    console.log('评论内容:', comment.commentContent);
    
    // 如果是子评论，显示父评论信息
    if (comment.parentId > 0) {
      console.log('回复给:', comment.parentCommentAuthorNickname);
      console.log('父评论内容:', comment.parentCommentContent);
    }
  });
}).catch(error => {
  console.error('调用失败:', error.message);
});
```

### Vue.js 组件示例
```vue
<template>
  <div>
    <h2>我的评论</h2>
    <div v-if="loading">加载中...</div>
    <div v-else>
      <div v-for="comment in comments" :key="comment.commentId" class="comment-item">
        <div class="comment-content">
          {{ comment.commentContent }}
        </div>
        
        <!-- 子评论显示父评论信息 -->
        <div v-if="comment.parentId > 0" class="parent-comment">
          <div class="parent-author">回复给：{{ comment.parentCommentAuthorNickname }}</div>
          <div class="parent-content">父评论：{{ comment.parentCommentContent }}</div>
        </div>
        
        <div class="comment-meta">
          <span>{{ comment.createTime }}</span>
          <span v-if="comment.isRootComment" class="root-tag">一级评论</span>
          <span v-else class="reply-tag">回复</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MyComments',
  data() {
    return {
      comments: [],
      loading: false
    }
  },
  methods: {
    async loadComments() {
      this.loading = true;
      try {
        // 调用方法：getMyCommentList
        const response = await this.$http.get('/campus/myComments', {
          params: { pageNum: 1, pageSize: 10 }
        });
        
        if (response.data.code === 200) {
          this.comments = response.data.data.records;
        }
      } catch (error) {
        console.error('加载失败:', error);
      } finally {
        this.loading = false;
      }
    }
  },
  mounted() {
    this.loadComments();
  }
}
</script>

<style scoped>
.comment-item {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
}

.parent-comment {
  background: #f5f5f5;
  border-left: 3px solid #409eff;
  padding: 10px;
  margin: 10px 0;
  font-size: 14px;
}

.parent-author {
  color: #409eff;
  font-weight: bold;
  margin-bottom: 5px;
}

.root-tag {
  background: #409eff;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.reply-tag {
  background: #67c23a;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}
</style>
```

## 后端实现参考

### Controller层方法
```java
/**
 * 获取我的评论列表（分页）
 * @param pageNum 页码，默认为1
 * @param pageSize 每页大小，默认为10
 * @return 我的评论列表
 */
@PreAuthorize("@ss.resourceAuth()")
@GetMapping(value = "/myComments", name = "获取我的评论列表")
public R getMyCommentList(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize) {
    Long userId = SecurityUtils.getUserId();
    
    try {
        PageResult<MyCommentListVo> myCommentList = 
                commentService.getMyCommentList(userId, pageNum, pageSize);
        return R.ok().put("data", myCommentList);
    } catch (Exception e) {
        return R.error("获取我的评论列表失败：" + e.getMessage());
    }
}
```

### Service层方法
```java
PageResult<MyCommentListVo> getMyCommentList(Long userId, Integer pageNum, Integer pageSize);
```

## 注意事项
1. 需要在请求头中包含有效的JWT Token
2. 只能查询当前登录用户自己的评论
3. 已删除的评论不会出现在结果中
4. 支持分页查询，避免一次性加载过多数据
5. 返回的帖子信息可能因为原帖被删除而部分缺失
6. **子评论会额外返回父评论内容和作者信息**

## 调试信息
接口会在控制台输出以下调试信息：
- 用户ID
- 页码和页面大小
- 异常信息（如有）
- 父评论查询结果

## 版本信息
- 当前版本: v1.1 (新增父评论内容支持)
- 最后更新: 2026-02-14