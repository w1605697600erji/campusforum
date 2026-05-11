import request from '@/utils/request'

/**
 * 上传图片
 */
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取当前用户上传的文件列表
 */
export function getMyFiles(params) {
  return request({
    url: '/files/my',
    method: 'get',
    params
  })
}
