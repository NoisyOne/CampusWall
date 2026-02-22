import request from '@/utils/request'

const api_name = `/campus`

export default {
    // 获取我的评论列表
    getMyCommentList(pageNum = 1, pageSize = 10) {
        return request({
            url: `${api_name}/myComments`,
            method: 'get',
            params: { pageNum, pageSize }
        })
    }
}