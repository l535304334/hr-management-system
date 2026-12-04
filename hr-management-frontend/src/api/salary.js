import request from '@/utils/request'

export const getSalaryList = (params) => {
  return request({
    url: '/salary/list',
    method: 'get',
    params
  })
}

export const createSalary = (data) => {
  return request({
    url: '/salary',
    method: 'post',
    data
  })
}

export const updateSalary = (data) => {
  return request({
    url: '/salary',
    method: 'put',
    data
  })
}

export const deleteSalary = (id) => {
  return request({
    url: `/salary/${id}`,
    method: 'delete'
  })
}