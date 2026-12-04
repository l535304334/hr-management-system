import request from '@/utils/request'

export const getAttendanceList = (params) => {
  return request({
    url: '/attendance/list',
    method: 'get',
    params
  })
}

export const checkIn = (empId) => {
  return request({
    url: '/attendance/check-in',
    method: 'post',
    params: { empId }
  })
}

export const checkOut = (empId) => {
  return request({
    url: '/attendance/check-out',
    method: 'post',
    params: { empId }
  })
}