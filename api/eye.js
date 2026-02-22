import request from '@/utils/request'

const api_name = `/campus/eye`

export default {
    // 添加插眼
    insertEye(targetType, targetId, commentId, remark) {
        return request({
            url: `${api_name}/insert`,
            method: 'post',
            params: { targetType, targetId, commentId, remark }
        })
    },

    // 取消插眼
    cancelEye(commentId) {
        return request({
            url: `${api_name}/cancel`,
            method: 'delete',
            params: { commentId }
        })
    },

    // 检查关注状态
    checkEyeStatus(targetType, targetId) {
        return request({
            url: `${api_name}/status`,
            method: 'get',
            params: { targetType, targetId }
        })
    },

    // 获取插眼列表
    getEyeList(pageNum = 1, pageSize = 10) {
        return request({
            url: `${api_name}/list`,
            method: 'get',
            params: { pageNum, pageSize }
        })
    },

    // ========== 插眼提醒相关接口 ==========

    // 发送插眼提醒
    sendEyeRemind(data) {
        return request({
            url: `${api_name}/remind/send`,
            method: 'post',
            data
        })
    },

    // 获取未读提醒数量
    getUnreadEyeRemindCount(userId) {
        return request({
            url: `${api_name}/remind/unreadCount`,
            method: 'get',
            params: { userId }
        })
    },

    // 获取提醒列表
    getEyeRemindList(userId) {
        return request({
            url: `${api_name}/remind/list`,
            method: 'get',
            params: { userId }
        })
    },

    // 标记提醒为已读
    markEyeRemindAsRead(remindId) {
        return request({
            url: `${api_name}/remind/read`,
            method: 'put',
            params: { remindId }
        })
    },

    // 标记所有提醒为已读
    markAllEyeRemindsAsRead(userId) {
        return request({
            url: `${api_name}/remind/readAll`,
            method: 'put',
            params: { userId }
        })
    },

    // 清除所有提醒
    clearAllEyeReminds(userId) {
        return request({
            url: `${api_name}/remind/clearAll`,
            method: 'delete',
            params: { userId }
        })
    }
}
