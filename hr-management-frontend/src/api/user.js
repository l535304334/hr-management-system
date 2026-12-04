import request from '@/utils/request'

export const login = (data) => {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export const logout = () => {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

export const getUserList = () => {
  return request({
    url: '/user/list',
    method: 'get'
  })
}

export const register = (data) => {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

export const getPendingUsers = () => {
  return request({
    url: '/user/pending',
    method: 'get'
  })
}

export const approveUser = (id, status) => {
  return request({
    url: `/user/${id}/approve`,
    method: 'put',
    params: { status }
  })
}
