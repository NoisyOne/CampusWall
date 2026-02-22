import request from '@/utils/request'

const api_name = `/campus/multipart`

export default {
  // 初始化图片分片上传
  initImageUpload(params) {
    return request({
      url: `${api_name}/image/init`,
      method: 'post',
      data: params
    })
  },

  // 初始化视频分片上传
  initVideoUpload(params) {
    return request({
      url: `${api_name}/video/init`,
      method: 'post',
      data: params
    })
  },

  // 上传分片
  uploadPart(uploadId, objectName, partNumber, file) {
    const formData = new FormData()
    formData.append('uploadId', uploadId)
    formData.append('objectName', objectName)
    formData.append('partNumber', partNumber)
    formData.append('file', file)
    return request({
      url: `${api_name}/upload`,
      method: 'post',
      data: formData
    })
  },

  // 完成分片上传
  completeUpload(params) {
    return request({
      url: `${api_name}/complete`,
      method: 'post',
      data: params
    })
  },

  // 检查分片是否已上传
  checkPartUploaded(uploadId, partNumber) {
    return request({
      url: `${api_name}/check/${uploadId}/${partNumber}`,
      method: 'get'
    })
  }
}