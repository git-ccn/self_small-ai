import request from './request'

/**
 * 用户知识总结列表（对应后端 GET /knowladge/listUserSummary）
 */
export function listUserKnowledgeSummaries() {
  return request({
    url: '/knowladge/listUserSummary',
    method: 'get'
  })
}

/**
 * 创建知识总结（对应后端 POST /api/knowladge/createSummary）
 * @param {{ title: string, content: string, id?: string }} data
 */
export function createKnowledgeSummary(data) {
  return request({
    url: '/knowladge/createSummary',
    method: 'post',
    data: {
      title: data.title,
      content: data.content,
      ...(data.id != null && data.id !== '' ? { id: data.id } : {})
    }
  })
}

/**
 * 更新知识总结（对应后端 POST /knowladge/updateSummary，id 必填）
 * @param {{ id: string, title: string, content: string }} data
 */
export function updateKnowledgeSummary(data) {
  return request({
    url: '/knowladge/updateSummary',
    method: 'post',
    data: {
      id: data.id,
      title: data.title,
      content: data.content
    }
  })
}

/**
 * 删除知识总结（对应后端 POST /knowladge/deleteSummary）
 * @param {{ id: string }} data
 */
export function deleteKnowledgeSummary(data) {
  return request({
    url: '/knowladge/deleteSummary',
    method: 'post',
    data: { id: data.id }
  })
}
