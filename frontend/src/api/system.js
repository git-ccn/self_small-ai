import request from './request'

// 获取系统健康状态
export function getHealthStatus() {
  return request({
    url: '/api/health',
    method: 'get'
  })
}

// 获取简单健康状态
export function getSimpleHealth() {
  return request({
    url: '/api/health/simple',
    method: 'get'
  })
}

// 获取系统详细信息
export function getSystemInfo() {
  return request({
    url: '/api/health/system',
    method: 'get'
  })
}

// 获取系统性能指标
export function getSystemMetrics() {
  return request({
    url: '/api/health/metrics',
    method: 'get'
  })
}

// 获取用户统计信息
export function getUserStats() {
  return request({
    url: '/auth/stats',
    method: 'get'
  })
}

// Redis操作 - 设置键值
export function setRedisKey(key, value, timeout) {
  return request({
    url: '/api/redis/set',
    method: 'post',
    params: {
      key,
      value,
      timeout: timeout || 60
    }
  })
}

// Redis操作 - 获取值
export function getRedisValue(key) {
  return request({
    url: `/api/redis/get/${key}`,
    method: 'get'
  })
}

// Redis操作 - 删除键
export function deleteRedisKey(key) {
  return request({
    url: `/api/redis/delete/${key}`,
    method: 'delete'
  })
}

// Redis操作 - 检查键是否存在
export function checkRedisKey(key) {
  return request({
    url: `/api/redis/exists/${key}`,
    method: 'get'
  })
}

// Redis操作 - 获取所有键
export function getAllRedisKeys(pattern = '*') {
  return request({
    url: '/api/redis/keys',
    method: 'get',
    params: { pattern }
  })
}

// Redis操作 - 递增
export function incrementRedisKey(key) {
  return request({
    url: `/api/redis/increment/${key}`,
    method: 'post'
  })
}

// Redis操作 - 递减
export function decrementRedisKey(key) {
  return request({
    url: `/api/redis/decrement/${key}`,
    method: 'post'
  })
}

// Redis操作 - 设置过期时间
export function setRedisExpire(key, timeout) {
  return request({
    url: `/api/redis/expire/${key}`,
    method: 'post',
    params: { timeout }
  })
}

// Redis操作 - 获取过期时间
export function getRedisExpire(key) {
  return request({
    url: `/api/redis/expire/${key}`,
    method: 'get'
  })
}

// Redis操作 - 批量删除键
export function batchDeleteRedisKeys(keys) {
  return request({
    url: '/api/redis/batch',
    method: 'delete',
    data: keys
  })
}

// Redis操作 - 获取Redis信息
export function getRedisInfo() {
  return request({
    url: '/api/redis/info',
    method: 'get'
  })
}

// Redis操作 - 清空所有键
export function flushAllRedisKeys() {
  return request({
    url: '/api/redis/flushall',
    method: 'delete'
  })
}

// Redis操作 - 获取键详细信息
export function getRedisKeyInfo(key) {
  return request({
    url: `/api/redis/key-info/${key}`,
    method: 'get'
  })
}

// Redis测试数据 - 初始化测试数据
export function initRedisTestData() {
  return request({
    url: '/api/redis/test/init',
    method: 'post'
  })
}

// Redis测试数据 - 清空测试数据
export function clearRedisTestData() {
  return request({
    url: '/api/redis/test/clear',
    method: 'delete'
  })
}

// Redis测试数据 - 获取统计信息
export function getRedisTestDataStats() {
  return request({
    url: '/api/redis/test/stats',
    method: 'get'
  })
}
