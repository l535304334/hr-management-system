import request from '@/utils/request'

export const getContractList = (params) => {
  return request({
    url: '/contract/list',
    method: 'get',
    params
  })
}

export const createContract = (data) => {
  return request({
    url: '/contract',
    method: 'post',
    data
  })
}

export const updateContract = (data) => {
  return request({
    url: '/contract',
    method: 'put',
    data
  })
}

export const deleteContract = (id) => {
  return request({
    url: `/contract/${id}`,
    method: 'delete'
  })
}