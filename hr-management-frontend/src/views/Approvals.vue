<template>
  <div class="page-container">
    <el-tabs type="border-card">
      <el-tab-pane label="绑定审批">
        <el-table :data="pendingBinds" border v-loading="bindsLoading">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="employeeName" label="员工姓名" width="120" />
          <el-table-column prop="username" label="绑定账号" width="120" />
          <el-table-column prop="createTime" label="申请时间" width="180">
            <template #default="{ row }">
              {{ row.createTime ? row.createTime.replace('T', ' ') : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="handleBindApprove(row.id, 1)">通过</el-button>
              <el-button type="danger" size="small" @click="handleBindApprove(row.id, 2)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="pendingBinds.length === 0" description="没有待审批的绑定申请" />
      </el-tab-pane>

      <el-tab-pane label="请假审批">
        <el-table :data="pendingLeaves" border v-loading="leavesLoading">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="empId" label="员工ID" width="80" />
          <el-table-column label="请假类型" width="90">
            <template #default="{ row }">
              {{ leaveTypeMap[row.leaveType] || '未知' }}
            </template>
          </el-table-column>
          <el-table-column prop="startDate" label="开始日期" width="120" />
          <el-table-column prop="endDate" label="结束日期" width="120" />
          <el-table-column prop="days" label="天数" width="70" />
          <el-table-column prop="reason" label="原因" min-width="150" show-overflow-tooltip />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="handleLeaveApprove(row.id, 1)">通过</el-button>
              <el-button type="danger" size="small" @click="handleLeaveApprove(row.id, 2)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="pendingLeaves.length === 0" description="没有待审批的请假申请" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBindRequests, approveBindRequest } from '@/api/employee'
import { getPendingLeaves, approveLeave } from '@/api/leave'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const pendingBinds = ref([])
const pendingLeaves = ref([])
const bindsLoading = ref(false)
const leavesLoading = ref(false)

const leaveTypeMap = {
  1: '事假',
  2: '病假',
  3: '年假',
  4: '婚假',
  5: '产假'
}

const loadPendingBinds = async () => {
  bindsLoading.value = true
  try {
    const res = await getBindRequests()
    pendingBinds.value = (res.data || []).filter(b => b.status === 0)
  } catch (e) {
    ElMessage.error('获取绑定审批列表失败')
  } finally {
    bindsLoading.value = false
  }
}

const loadPendingLeaves = async () => {
  leavesLoading.value = true
  try {
    const res = await getPendingLeaves({ page: 1, size: 100 })
    pendingLeaves.value = (res.data?.records || []).filter(l => l.status === 0)
  } catch (e) {
    ElMessage.error('获取请假审批列表失败')
  } finally {
    leavesLoading.value = false
  }
}

const handleBindApprove = async (id, status) => {
  try {
    const text = status === 1 ? '通过' : '拒绝'
    await ElMessageBox.confirm(`确定要${text}该绑定申请吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await approveBindRequest(id, status)
    ElMessage.success(`已${text}`)
    loadPendingBinds()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleLeaveApprove = async (id, status) => {
  try {
    const text = status === 1 ? '通过' : '拒绝'
    await ElMessageBox.confirm(`确定要${text}该请假申请吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await approveLeave(id, status, userStore.userInfo.userId)
    ElMessage.success(`已${text}`)
    loadPendingLeaves()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadPendingBinds()
  loadPendingLeaves()
})
</script>

<style scoped>
.page-container { height: 100%; }
</style>
