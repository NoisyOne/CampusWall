import mentionApi from "@/api/mention";

/**
 * 统一处理@通知发送的服务模块
 */

/**
 * 发送@通知的统一方法
 * @param {Object} options - 通知参数
 * @param {Object} options.sender - 发送者信息
 * @param {Array} options.mentions - 被@的用户列表
 * @param {String} options.contentType - 内容类型 ('comment' 或 'publish')
 * @param {String} options.messageType - 消息类型 ('mention' 或 'comment' 或 'private')
 * @param {Long} options.contentId - 内容ID
 * @param {Long} options.commentId - 评论ID (可选)
 * @param {String} options.commentContent - 内容文本
 * @param {Long} options.createdCommentId - 创建的ID (评论ID或内容ID)
 */
export function sendMentionNotifications(options) {
  const {
    sender,
    mentions,
    contentType,
    messageType,
    contentId,
    commentContent,
    createdCommentId
  } = options;

  // 检查必要参数
  if (!sender || !sender.userId) {
    console.warn('发送者信息不完整，无法发送@通知');
    return Promise.resolve();
  }

  if (!mentions || !Array.isArray(mentions) || mentions.length === 0) {
    console.warn('没有@用户，无需发送@通知');
    return Promise.resolve();
  }

  if (!contentType) {
    console.warn('内容类型为空，无法发送@通知');
    return Promise.resolve();
  }

  // 对于评论类型，contentId是必需的
  if (contentType === 'comment' && !contentId) {
    console.warn('评论类型缺少内容ID，无法发送@通知');
    return Promise.resolve();
  }

  // 过滤出有效的@用户
  const validMentions = mentions.filter(m => m && m.id);

  if (validMentions.length === 0) {
    console.warn('没有有效的@用户，无需发送@通知');
    return Promise.resolve();
  }

  // 构造并发送通知
  const promises = validMentions.map(m => {
    const notification = {
      senderId: sender.userId,
      senderName: sender.nickName || sender.userName || '',
      senderAvatar: sender.avatar || '',
      receiverId: m.id,
      receiverName: (m.nickName || (m.text ? String(m.text).replace(/^@/, '') : '')),
      contentType: contentType,
      messageType: messageType,
      contentId: contentId ? contentId: null,
      commentId:createdCommentId?createdCommentId:null,
      content: commentContent?commentContent:null
    };

    // 如果是新创建的内容或评论，使用返回的ID
    if (createdCommentId) {
      if (contentType === 'comment') {
        notification.commentId = createdCommentId;
      } else if (contentType === 'publish') {
        notification.contentId = contentId;
      }
    }

    console.log('发送@通知:', notification);

    return mentionApi.sendMentionNotification(notification)
      .then(response => {
        console.log('@通知发送成功:', response);
        return response;
      })
      .catch(error => {
        console.error('@通知发送失败:', error);
        // 即使单个通知发送失败，也不影响其他通知的发送
        return Promise.resolve();
      });
  });

  // 等待所有通知发送完成
  return Promise.all(promises);
}

/**
 * 从MentionInput组件获取的mentions数据构造用户信息
 * @param {Array} mentions - MentionInput组件传出的mentions数据
 * @returns {Array} 格式化后的用户信息数组
 */
export function formatMentionUsers(mentions) {
  if (!mentions || !Array.isArray(mentions)) {
    return [];
  }

  return mentions
    .filter(m => m && m.id) // 过滤有效用户
    .map(m => ({
      id: Long(m.id),
      nickName: m.nickName,
      text: m.text
    }));
}

/**
 * 将值转换为Long类型
 * @param {*} value - 需要转换的值
 * @returns {Number} 转换后的Long类型数值
 */
function Long(value) {
  if (value === null || value === undefined) {
    return null;
  }

  const num = Number(value);
  if (isNaN(num)) {
    return null;
  }

  return Math.floor(num);
}

export default {
  sendMentionNotifications,
  formatMentionUsers
};
