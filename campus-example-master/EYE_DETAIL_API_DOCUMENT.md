# 插眼详情API对接文档

## 接口概述
本文档描述了插眼详情查询接口的返回字段结构，包括帖子插眼和评论插眼两种情况下的数据返回格式。

## 基础信息
- **接口地址**: `/campus/eye/list`
- **请求方式**: GET
- **认证方式**: JWT Token

## 请求参数
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认为1 |
| pageSize | Integer | 否 | 每页大小，默认为10 |

## 响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "rows": [
      // 插眼详情对象数组
    ],
    "total": 25,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

## 插眼详情对象结构

### 通用字段
```json
{
  "eyeId": 1001,
  "targetType": 1,
  "targetId": 12345,
  "createTime": "2024-02-10 10:30:00",
  "remark": "这是一条有趣的评论"
}
```

### 帖子插眼 (targetType = 1)
当targetType为1时，返回以下字段：

```json
{
  "eyeId": 1001,
  "targetType": 1,
  "targetId": 12345,
  "createTime": "2024-02-10 10:30:00",
  "remark": "这是一条有趣的评论",
  "postAuthorNickname": "用户名",
  "postContent": "这是帖子的内容...",
  "postImageUrl": "http://example.com/image1.jpg"
}
```

### 评论插眼 (targetType = 2)
当targetType为2时，返回以下字段：

```json
{
  "eyeId": 1002,
  "targetType": 2,
  "targetId": 67890,
  "createTime": "2024-02-10 10:30:00",
  "remark": "很有见地",
  "commentAuthorNickname": "评论者用户名",
  "commentContent": "这是评论的内容...",
  "commentId": 67890,
  "postAuthorNickname": "帖子作者用户名",
  "postContent": "这是原帖的内容...",
  "postImageUrls": ["http://example.com/image1.jpg", "http://example.com/image2.jpg"]
}
```

## 字段说明

### 通用字段说明
| 字段名 | 类型 | 说明 |
|--------|------|------|
| eyeId | Long | 插眼记录ID |
| targetType | Integer | 目标类型：1=帖子，2=评论 |
| targetId | Long | 目标ID（帖子ID或评论ID） |
| createTime | String | 创建时间，格式：yyyy-MM-dd HH:mm:ss |
| remark | String | 插眼备注内容 |

### 帖子相关字段说明
| 字段名 | 类型     | 说明 |
|--------|--------|------|
| postAuthorNickname | String | 帖子发布者的昵称 |
| postContent | String | 帖子的文字内容 |
| postImageUrls | String | 帖子的图片URL列表（可能为空） |

### 评论相关字段说明
| 字段名 | 类型 | 说明 |
|--------|------|------|
| commentAuthorNickname | String | 评论发布者的昵称 |
| commentContent | String | 评论的文字内容 |
| commentId | Long | 评论ID |

## 数据来源说明

### 用户信息获取
- **用户昵称**: 通过`SysUserMapper.selectUserById()`获取用户信息
- **用户头像**: 通过用户实体的`avatar`字段获取

### 帖子信息获取
- **帖子内容**: 通过`ContentMapper.selectById()`获取帖子实体
- **帖子状态检查**: 只返回`delFlag=0`且`status=1`(正常状态)的帖子
- **图片资源**: 通过`CampusFileMapper.getContentFile()`获取帖子关联的文件URL

### 评论信息获取
- **评论内容**: 通过`CommentMapper.selectById()`获取评论实体
- **评论状态检查**: 只返回`delFlag=0`的评论
- **关联帖子**: 通过评论的`contentId`字段获取原帖信息

## 注意事项

1. **数据有效性**: 接口会自动过滤已删除或下架的内容，无效数据不会返回
2. **图片资源**: `postImageUrls`字段可能为空数组，表示该帖子无图片
3. **时间格式**: 所有时间字段均采用`yyyy-MM-dd HH:mm:ss`格式
4. **分页支持**: 接口支持分页查询，可通过pageNum和pageSize参数控制
5. **权限控制**: 需要有效的JWT Token才能访问该接口

## 错误响应示例

```json
{
  "code": 500,
  "message": "用户ID无效",
  "data": null
}
```

## 使用示例

### JavaScript/Fetch 示例
```javascript
// 获取第一页插眼列表
fetch('/campus/eye/list?pageNum=1&pageSize=10', {
  method: 'GET',
  headers: {
    'Authorization': 'Bearer ' + token,
    'Content-Type': 'application/json'
  }
})
.then(response => response.json())
.then(data => {
  console.log('插眼列表:', data.data.rows);
  console.log('总记录数:', data.data.total);
});
```

### 帖子插眼数据处理示例
```javascript
const eyeDetail = {
  eyeId: 1001,
  targetType: 1,
  targetId: 12345,
  createTime: "2024-02-10 10:30:00",
  remark: "值得收藏",
  postAuthorNickname: "校园生活分享",
  postContent: "今天在图书馆发现了好多有趣的书籍...",
  postImageUrls: [
    "http://example.com/uploads/post1.jpg",
    "http://example.com/uploads/post2.jpg"
  ]
};

// 显示帖子信息
console.log(`帖子作者: ${eyeDetail.postAuthorNickname}`);
console.log(`帖子内容: ${eyeDetail.postContent}`);
console.log(`预览图片: ${eyeDetail.postImageUrl || '无图片'}`);
```

### 评论插眼数据处理示例
```javascript
const eyeDetail = {
  eyeId: 1002,
  targetType: 2,
  targetId: 67890,
  createTime: "2024-02-10 10:30:00",
  remark: "观点很独特",
  commentAuthorNickname: "学术讨论者",
  commentContent: "我认为这个观点还需要更多数据支撑",
  commentId: 67890,
  postAuthorNickname: "科研分享",
  postContent: "关于人工智能发展的几点思考...",
  postImageUrls: []
};

// 显示评论相关信息
console.log(`评论者: ${eyeDetail.commentAuthorNickname}`);
console.log(`评论内容: ${eyeDetail.commentContent}`);
console.log(`原帖作者: ${eyeDetail.postAuthorNickname}`);
console.log(`原帖内容: ${eyeDetail.postContent}`);
```
