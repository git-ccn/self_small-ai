import request from './request'

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/api/users',
    method: 'get',
    params
  })
}

// 分页获取用户
export function getUserPage(params) {
  return request({
    url: '/api/users/page',
    method: 'get',
    params: {
      page: params.page || 0,
      size: params.size || 10,
      sort: params.sort || 'id',
      direction: params.direction || 'asc'
    }
  })
}

// 根据ID获取用户
export function getUserById(id) {
  return request({
    url: `/api/users/${id}`,
    method: 'get'
  })
}

// 创建用户
export function createUser(data) {
  return request({
    url: '/api/users',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/api/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/api/users/${id}`,
    method: 'delete'
  })
}

// 根据状态获取用户
export function getUsersByStatus(status) {
  return request({
    url: `/api/users/status/${status}`,
    method: 'get'
  })
}

// 获取活跃用户统计
export function getActiveUserCount() {
  return request({
    url: '/api/users/stats/active',
    method: 'get'
  })
}

// 检查用户名是否存在
export function checkUsername(username) {
  return request({
    url: '/api/users/check-username',
    method: 'get',
    params: { username }
  })
}

// 检查邮箱是否存在
export function checkEmail(email) {
  return request({
    url: '/api/users/check-email',
    method: 'get',
    params: { email }
  })
}

// 搜索用户
export function searchUsers(params) {
  return request({
    url: '/api/users/search',
    method: 'get',
    params: {
      keyword: params.keyword,
      page: params.page || 0,
      size: params.size || 10
    }
  })
}

// 批量删除用户
export function batchDeleteUsers(ids) {
  return request({
    url: '/api/users/batch',
    method: 'delete',
    data: ids
  })
}

// 更新用户状态
export function updateUserStatus(id, status) {
  return request({
    url: `/api/users/${id}/status`,
    method: 'put',
    params: { status }
  })
}
