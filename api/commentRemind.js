import request from '@/utils/request'

const api_name = `/campus/comment/remind`

export default {
  // 发送评论提醒
  sendCommentRemind(data) {
    return request({
      url: `${api_name}/send`,
      method: 'post',
      data
    })
  },

  // 获取未读评论提醒数量
  getUnreadCommentRemindCount(userId) {
    return request({
      url: `${api_name}/unreadCount`,
      method: 'get',
      params: { userId }
    })
  },

  // 获取评论提醒列表
  getCommentRemindList(userId) {
    return request({
      url: `${api_name}/list`,
      method: 'get',
      params: { userId }
    })
  },

  // 标记评论提醒为已读
  markCommentRemindAsRead(remindId) {
    return request({
      url: `${api_name}/read`,
      method: 'put',
      params: { remindId }
    })
  },

  // 标记所有评论提醒为已读
  markAllCommentRemindsAsRead(userId) {
    return request({
      url: `${api_name}/readAll`,
      method: 'put',
      params: { userId }
    })
  },

  // 清除所有评论提醒
  clearAllCommentReminds(userId) {
    return request({
      url: `${api_name}/clearAll`,
      method: 'delete',
      params: { userId }
    })
  }
}
