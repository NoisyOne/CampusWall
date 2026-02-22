import request from '@/utils/request'

// 初始化分片上传
export function initMultipartUpload(data) {
  return request({
    url: '/oss/multipart/init',
    method: 'post',
    data: data
  })
}

// 上传分片
export function uploadPart(data) {
  return request({
    url: '/oss/multipart/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 完成分片上传
export function completeMultipartUpload(data) {
  return request({
    url: '/oss/multipart/complete',
    method: 'post',
    data: data
  })
}

// 普通文件上传
export function uploadFile(data) {
  return request({
    url: '/oss/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}