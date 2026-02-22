import request from '@/utils/request'

const api_name = `/oss`

export default {
  // 上传文件
  uploadFile(file) {
    return request({
      url: `${api_name}/upload`,
      method: 'post',
      data: file
    })
  },
  
  // 上传头像
  uploadAvatar(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return request({
      url: `${api_name}/upload/avatar`,
      method: 'post',
      data: formData
    })
  },
  
  // 上传帖子图片附件
  uploadPostPicture(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return request({
      url: `${api_name}/upload/post/picture`,
      method: 'post',
      data: formData
    })
  },
  
  // 上传帖子视频附件
  uploadPostVideo(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return request({
      url: `${api_name}/upload/post/video`,
      method: 'post',
      data: formData
    })
  },
  
  // 初始化分片上传
  initMultipartUpload(params) {
    return request({
      url: `${api_name}/multipart/init`,
      method: 'post',
      data: params
    })
  },
  
  // 初始化头像分片上传
  initAvatarMultipartUpload(params) {
    return request({
      url: `${api_name}/multipart/init/avatar`,
      method: 'post',
      data: params
    })
  },
  
  // 初始化帖子图片分片上传
  initPostPictureMultipartUpload(params) {
    return request({
      url: `${api_name}/multipart/init/post/picture`,
      method: 'post',
      data: params
    })
  },
  
  // 初始化帖子视频分片上传
  initPostVideoMultipartUpload(params) {
    return request({
      url: `${api_name}/multipart/init/post/video`,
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
      url: `${api_name}/multipart/upload`,
      method: 'post',
      data: formData
    })
  },
  
  // 完成分片上传
  completeMultipartUpload(params) {
    return request({
      url: `${api_name}/multipart/complete`,
      method: 'post',
      data: params
    })
  }
}