<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考勤管理</span>
          <div class="header-actions">
            <span style="margin-right: 12px;font-size:14px;">当前员工ID：</span>
            <el-input-number
              v-model="currentEmpId"
              :min="1"
              placeholder="员工ID"
              style="width: 150px; margin-right: 12px"
            />
            <el-button type="success" @click="handleCheckIn">
              <el-icon><DocumentAdd /></el-icon>
              签到
            </el-button>
            <el-button type="warning" @click="handleCheckOut">
              <el-icon><DocumentChecked /></el-icon>
              签退
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="queryParams">
        <el-form-item label="员工ID">
          <el-input v-model="queryParams.empId" type="number" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%" v-loading="listLoading">
        <el-table-column prop="empId" label="员工ID" width="100" />
        <el-table-column prop="checkIn" label="签到时间" width="180" />
        <el-table-column prop="checkOut" label="签退时间" width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getCheckStatus(row)">
              {{ getCheckStatusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAttendanceList, checkIn, checkOut } from '@/api/attendance'
import { getCurrentEmployee } from '@/api/employee'

const tableData = ref([])
const total = ref(0)
const currentEmpId = ref(null)
const listLoading = ref(false)

const queryParams = reactive({
  page: 1,
  size: 10,
  empId: null
})

const getList = async () => {
  listLoading.value = true
  try {
    const res = await getAttendanceList(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('获取考勤记录失败')
  } finally {
    listLoading.value = false
  }
}

const resetQuery = () => {
  queryParams.empId = null
  queryParams.page = 1
  getList()
}

const handleCheckIn = async () => {
  if (!currentEmpId.value) {
    ElMessage.warning('请输入员工ID')
    return
  }
  try {
    await ElMessageBox.confirm('确定要进行签到吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await checkIn(currentEmpId.value)
    ElMessage.success('签到成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '签到失败')
    }
  }
}

const handleCheckOut = async () => {
  if (!currentEmpId.value) {
    ElMessage.warning('请输入员工ID')
    return
  }
  try {
    await ElMessageBox.confirm('确定要进行签退吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await checkOut(currentEmpId.value)
    ElMessage.success('签退成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '签退失败')
    }
  }
}

const getCheckStatus = (row) => {
  if (row.checkIn && row.checkOut) {
    return 'success'
  } else if (row.checkIn) {
    return 'warning'
  } else {
    return 'info'
  }
}

const getCheckStatusText = (row) => {
  if (row.checkIn && row.checkOut) {
    return '已完成'
  } else if (row.checkIn) {
    return '已签到'
  } else {
    return '待签到'
  }
}

const initCurrentEmployee = async () => {
  try {
    const res = await getCurrentEmployee()
    currentEmpId.value = res.data.id
  } catch (error) {
    console.log('当前用户未绑定员工，请手动输入员工ID')
  }
}

onMounted(() => {
  initCurrentEmployee()
  getList()
})
</script>

<style scoped>
.page-container { height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-actions { display: flex; align-items: center; }
:deep(.el-pagination) { display: flex; }
</style>