<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>请假申请</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            申请请假
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryParams">
        <el-form-item label="员工ID">
          <el-input v-model="queryParams.empId" type="number" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="empId" label="员工ID" width="100" />
        <el-table-column prop="employeeName" label="员工姓名" width="120" />
        <el-table-column prop="leaveType" label="请假类型" width="120">
          <template #default="{ row }">
            {{ getLeaveTypeText(row.leaveType) }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="leaveDays" label="请假天数" width="100" />
        <el-table-column prop="reason" label="请假原因" min-width="150" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link size="small" @click="handleApprove(row, 1)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleApprove(row, 2)">拒绝</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" title="申请请假" width="500px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="员工ID" prop="empId">
          <el-input v-model="formData.empId" type="number" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="员工姓名" prop="employeeName">
          <el-input v-model="formData.employeeName" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="formData.leaveType" placeholder="请选择" style="width: 100%">
            <el-option label="事假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="年假" :value="3" />
            <el-option label="婚假" :value="4" />
            <el-option label="产假" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="formData.startDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="formData.endDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="请假天数">
          <span style="font-size: 16px; font-weight: bold; color: #409EFF;">{{ computedLeaveDays }} 天</span>
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="formData.reason" type="textarea" placeholder="请输入" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLeaveList, createLeave, approveLeave, deleteLeave } from '@/api/leave'
import { getCurrentEmployee } from '@/api/employee'

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const listLoading = ref(false)
const formRef = ref(null)
const approverEmpId = ref(null)

const queryParams = reactive({ page: 1, size: 10, empId: null, status: null })

const handleSearch = () => {
  queryParams.page = 1
  getList()
}

const handleReset = () => {
  queryParams.empId = null
  queryParams.status = null
  queryParams.page = 1
  getList()
}

const formData = reactive({
  id: null,
  empId: null,
  employeeName: '',
  leaveType: null,
  startDate: '',
  endDate: '',
  leaveDays: 1,
  reason: '',
  status: 0
})

const computedLeaveDays = computed(() => {
  if (formData.startDate && formData.endDate) {
    const start = new Date(formData.startDate)
    const end = new Date(formData.endDate)
    if (end >= start) {
      return Math.round((end - start) / (1000 * 60 * 60 * 24)) + 1
    }
  }
  return 1
})

const formRules = {
  empId: [{ required: true, message: '请输入员工ID', trigger: 'blur' }],
  employeeName: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const getList = async () => {
  listLoading.value = true
  try {
    const res = await getLeaveList(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('获取请假列表失败')
  } finally {
    listLoading.value = false
  }
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleApprove = async (row, status) => {
  if (!approverEmpId.value) {
    ElMessage.warning('请先绑定当前用户与员工，才能进行审批')
    return
  }
  try {
    const text = status === 1 ? '通过' : '拒绝'
    await ElMessageBox.confirm(`确定要${text}该请假申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveLeave(row.id, status, approverEmpId.value)
    ElMessage.success(`已${text}申请`)
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该请假申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteLeave(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    await createLeave({ ...formData, leaveDays: computedLeaveDays.value })
    ElMessage.success('申请提交成功')
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

const resetForm = () => {
  formData.id = null
  formData.empId = null
  formData.employeeName = ''
  formData.leaveType = null
  formData.startDate = ''
  formData.endDate = ''
  formData.leaveDays = 1
  formData.reason = ''
  formData.status = 0
  formRef.value?.resetFields()
}

const getStatusType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'warning'
}

const getStatusText = (status) => {
  if (status === 1) return '已通过'
  if (status === 2) return '已拒绝'
  return '待审批'
}

const getLeaveTypeText = (type) => {
  const map = { 1: '事假', 2: '病假', 3: '年假', 4: '婚假', 5: '产假' }
  return map[type] || '-'
}

const initCurrentEmployee = async () => {
  try {
    const res = await getCurrentEmployee()
    approverEmpId.value = res.data.id
  } catch (error) {
    console.log('当前用户未绑定员工，审批功能不可用')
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
:deep(.el-pagination) { display: flex; }
</style>