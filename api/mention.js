import request from '@/utils/request'

const api_name = `/api/mention`

export default {
  // 发送@通知
  sendMentionNotification(notification) {
    return request({
      url: `${api_name}/send`,
      method: 'post',
      data: notification
    })
  },

  // 获取用户的@通知列表
  getMentionNotifications(userId, messageType) {
    return request({
      url: `${api_name}/list`,
      method: 'get',
      params: {
        userId,
        messageType
      }
    })
  },

  // 标记@通知为已读
  markNotificationAsRead(mentionId) {
    return request({
      url: `${api_name}/read`,
      method: 'put',
      params: {mentionId}
    })
  },

  // 标记所有@通知为已读
  markAllNotificationsAsRead(userId) {
    return request({
      url: `${api_name}/readAll`,
      method: 'put',
      params: { userId }
    })
  },

  // 删除@通知
  deleteNotification(notificationId) {
    return request({
      url: `${api_name}/delete/${notificationId}`,
      method: 'delete'
    })
  },

  // 清空所有@通知
  clearAllNotifications(userId) {
    return request({
      url: `${api_name}/clearAll`,
      method: 'delete',
      params: { userId }
    })
  },

  // 获取未读@通知数量
  getUnreadCount(userId) {
    return request({
      url: `${api_name}/unreadCount`,
      method: 'get',
      params: { userId }
    })
  },

  // 用户上线通知
  userOnline(userID) {
    return request({
      url: `${api_name}/online`,
      method: 'post',
      params: { userID }
    })
  },

  // 用户离线通知
  userOffline(userId) {
    return request({
      url: `${api_name}/offline`,
      method: 'post',
      params: { userId }
    })
  },

  // 获取用户在线状态
  getUserOnlineStatus(userId) {
    return request({
      url: `${api_name}/status/${userId}`,
      method: 'get'
    })
  },

  // 获取评论消息列表（预留接口）
  getCommentNotifications(userId, page = 1, size = 20) {
    return request({
      url: `${api_name}/comment/list`,
      method: 'get',
      params: { userId, page, size }
    })
  },

  // 获取私信消息列表（预留接口）
  getPrivateMessageNotifications(userId, page = 1, size = 20) {
    return request({
      url: `${api_name}/private/list`,
      method: 'get',
      params: { userId, page, size }
    })
  },

  // 清空评论消息（预留接口）
  clearCommentNotifications(userId) {
    return request({
      url: `${api_name}/comment/clearAll`,
      method: 'delete',
      params: { userId }
    })
  },

  // 清空私信消息（预留接口）
  clearPrivateMessageNotifications(userId) {
    return request({
      url: `${api_name}/private/clearAll`,
      method: 'delete',
      params: { userId }
    })
  }
}
