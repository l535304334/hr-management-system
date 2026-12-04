<template>
  <el-container class="layout-container">
    <el-aside width="220px">
      <div class="logo">
        <h3>HR管理系统</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="side-menu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item v-if="canManageEmployee" index="/employee">
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </el-menu-item>
        <el-menu-item v-if="canManageDept" index="/department">
          <el-icon><OfficeBuilding /></el-icon>
          <span>部门管理</span>
        </el-menu-item>
        <el-menu-item v-if="canManageContract" index="/contract">
          <el-icon><Document /></el-icon>
          <span>合同管理</span>
        </el-menu-item>
        <el-menu-item index="/attendance">
          <el-icon><Timer /></el-icon>
          <span>考勤管理</span>
        </el-menu-item>
        <el-menu-item v-if="canManageSalary" index="/salary">
          <el-icon><Money /></el-icon>
          <span>薪资管理</span>
        </el-menu-item>
        <el-menu-item index="/leave">
          <el-icon><Tickets /></el-icon>
          <span>请假申请</span>
        </el-menu-item>
        <el-menu-item v-if="hasRole(['ADMIN', 'HR'])" index="/approvals">
          <el-icon><Checked /></el-icon>
          <span>审批中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header>
        <div class="header-left">
          <span>{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userStore.userInfo.name || userStore.userInfo.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { logout as logoutApi } from '@/api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const roles = computed(() => userStore.userInfo.roles || [])

const hasRole = (targetRoles) => roles.value.some((r) => targetRoles.includes(r))

const canManageEmployee = computed(() => hasRole(['ADMIN', 'HR']))
const canManageDept = computed(() => hasRole(['ADMIN', 'HR']))
const canManageContract = computed(() => hasRole(['ADMIN', 'HR']))
const canManageSalary = computed(() => hasRole(['ADMIN', 'HR']))

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || 'HR管理系统')

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      try {
        await logoutApi()
      } catch (e) {
        console.log('退出登录请求失败，继续本地清理')
      }
      userStore.logout()
      ElMessage.success('退出成功')
      router.push('/login')
    } catch {
    }
  }
}
</script>

<style scoped>
.layout-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  background-color: #263445;
}

.logo h3 {
  color: white;
  font-size: 18px;
  margin: 0;
}

.side-menu {
  border: none;
}

.el-header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left span {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.header-right .user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
