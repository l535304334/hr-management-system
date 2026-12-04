import request from '@/utils/request'

export const getLeaveList = (params) => {
  return request({
    url: '/leave-application/list',
    method: 'get',
    params
  })
}

export const getPendingLeaves = (params) => {
  return request({
    url: '/leave-application/pending',
    method: 'get',
    params
  })
}

export const createLeave = (data) => {
  return request({
    url: '/leave-application',
    method: 'post',
    data
  })
}

export const approveLeave = (id, status, approverId) => {
  return request({
    url: `/leave-application/${id}/approve`,
    method: 'put',
    params: { status, approverId }
  })
}

export const deleteLeave = (id) => {
  return request({
    url: `/leave-application/${id}`,
    method: 'delete'
  })
}