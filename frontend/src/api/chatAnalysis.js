import request from './request'

// 上传聊天记录
export function uploadChatRecord(data) {
  return request({
    url: '/api/chat-analysis/upload',
    method: 'post',
    data
  })
}

// 分析聊天记录语气
export function analyzeTone(id) {
  return request({
    url: `/api/chat-analysis/analyze/${id}`,
    method: 'post'
  })
}

// 生成模拟回复
export function generateSimulatedReply(data) {
  return request({
    url: '/api/chat-analysis/practice',
    method: 'post',
    data
  })
}

// 获取聊天记录列表
export function getChatRecords() {
  return request({
    url: '/api/chat-analysis/records',
    method: 'get'
  })
}

// 获取聊天记录详情
export function getChatRecord(id) {
  return request({
    url: `/api/chat-analysis/records/${id}`,
    method: 'get'
  })
}

// 删除聊天记录
export function deleteChatRecord(id) {
  return request({
    url: `/api/chat-analysis/records/${id}`,
    method: 'delete'
  })
}

// 解析聊天记录
export function parseChatContent(content, chatType) {
  return request({
    url: '/api/chat-analysis/parse',
    method: 'post',
    data: { content, chatType }
  })
}

// 获取支持的消息类型
export function getSupportedTypes() {
  return request({
    url: '/api/chat-analysis/supported-types',
    method: 'get'
  })
}
