import request from './request'

const baseUrl = `${process.env.NODE_ENV === 'production' ? 'http://150.158.3.53:8081' : 'http://localhost:8081'}`;

// 创建工作流
export function createWorkflow(data) {
  return request({
    url: `${baseUrl}/api/workflow`,
    method: 'post',
    data
  })
}

// 更新工作流
export function updateWorkflow(id, data) {
  return request({
    url: `${baseUrl}/api/workflow/${id}`,
    method: 'put',
    data
  })
}

// 删除工作流
export function deleteWorkflow(id) {
  return request({
    url: `${baseUrl}/api/workflow/${id}`,
    method: 'delete'
  })
}

// 获取工作流详情
export function getWorkflow(id) {
  return request({
    url: `${baseUrl}/api/workflow/${id}`,
    method: 'get'
  })
}

// 获取工作流列表
export function getWorkflows(creatorId) {
  return request({
    url: `${baseUrl}/api/workflow`,
    method: 'get',
    params: { creatorId }
  })
}

// 执行工作流
export function executeWorkflow(id, data) {
  return request({
    url: `${baseUrl}/api/workflow/${id}/execute`,
    method: 'post',
    data
  })
}

// 获取工作流执行记录
export function getWorkflowExecutions(workflowId) {
  return request({
    url: `${baseUrl}/api/workflow/${workflowId}/executions`,
    method: 'get'
  })
}

// 获取执行记录详情
export function getWorkflowExecution(executionId) {
  return request({
    url: `${baseUrl}/api/workflow/execution/${executionId}`,
    method: 'get'
  })
}
