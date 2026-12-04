import request from '@/utils/request'

export const getEmployeeList = (params) => {
  return request({
    url: '/employee/list',
    method: 'get',
    params
  })
}

export const getEmployeeById = (id) => {
  return request({
    url: `/employee/${id}`,
    method: 'get'
  })
}

export const getCurrentEmployee = () => {
  return request({
    url: '/employee/current',
    method: 'get'
  })
}

export const createEmployee = (data) => {
  return request({
    url: '/employee',
    method: 'post',
    data
  })
}

export const updateEmployee = (data) => {
  return request({
    url: '/employee',
    method: 'put',
    data
  })
}

export const deleteEmployee = (id) => {
  return request({
    url: `/employee/${id}`,
    method: 'delete'
  })
}

export const bindUser = (empId, userId) => {
  return request({
    url: `/employee/${empId}/bind-user`,
    method: 'put',
    data: { userId }
  })
}

export const unwrapUser = (empId) => {
  return request({
    url: `/employee/${empId}/unbind-user`,
    method: 'put'
  })
}

export const getBindRequests = () => {
  return request({
    url: '/employee/bind-requests',
    method: 'get'
  })
}

export const approveBindRequest = (id, status) => {
  return request({
    url: `/employee/bind-requests/${id}/approve`,
    method: 'put',
    params: { status }
  })
}