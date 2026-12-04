import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'employee',
        name: 'Employee',
        component: () => import('@/views/employee/EmployeeList.vue'),
        meta: { title: '员工管理' }
      },
      {
        path: 'contract',
        name: 'Contract',
        component: () => import('@/views/contract/ContractList.vue'),
        meta: { title: '合同管理' }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/attendance/AttendanceList.vue'),
        meta: { title: '考勤管理' }
      },
      {
        path: 'salary',
        name: 'Salary',
        component: () => import('@/views/salary/SalaryList.vue'),
        meta: { title: '薪资管理' }
      },
      {
        path: 'department',
        name: 'Department',
        component: () => import('@/views/department/DepartmentList.vue'),
        meta: { title: '部门管理' }
      },
      {
        path: 'leave',
        name: 'Leave',
        component: () => import('@/views/leave/LeaveList.vue'),
        meta: { title: '请假申请' }
      },
      {
        path: 'approvals',
        name: 'Approvals',
        component: () => import('@/views/Approvals.vue'),
        meta: { title: '审批中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const isTokenExpired = (token) => {
  if (!token) return true
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    return Date.now() >= payload.exp * 1000
  } catch {
    return true
  }
}

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.path === '/login' && userStore.token && !isTokenExpired(userStore.token)) {
    next('/')
    return
  }

  if (to.meta.requiresAuth) {
    if (!userStore.token || isTokenExpired(userStore.token)) {
      userStore.logout()
      next('/login')
      return
    }
  }

  next()
})

export default router