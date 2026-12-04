import request from '@/utils/request'

export const getEmployeeStats = () => {
  return request({
    url: '/stats/employee-structure',
    method: 'get'
  })
}

export const getAttendanceStats = (year, month) => {
  return request({
    url: '/stats/attendance-monthly',
    method: 'get',
    params: { year, month }
  })
}

export const getSalaryStats = (year) => {
  return request({
    url: '/stats/salary-cost',
    method: 'get',
    params: { year }
  })
}

export const getOverviewStats = () => {
  return request({
    url: '/stats/overview',
    method: 'get'
  })
}