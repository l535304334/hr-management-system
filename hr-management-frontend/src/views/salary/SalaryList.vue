<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>薪资管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增薪资
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryParams">
        <el-form-item label="员工ID">
          <el-input v-model="queryParams.empId" type="number" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="薪资月份">
          <el-date-picker
            v-model="queryParams.salaryMonth"
            type="month"
            placeholder="请选择"
            clearable
            value-format="YYYY-MM"
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%" v-loading="listLoading">
        <el-table-column prop="empId" label="员工ID" width="100" />
        <el-table-column prop="salaryMonth" label="薪资月份" width="120" />
        <el-table-column prop="basicSalary" label="基本工资" width="120">
          <template #default="{ row }">
            ¥{{ row.basicSalary }}
          </template>
        </el-table-column>
        <el-table-column prop="bonus" label="奖金" width="100">
          <template #default="{ row }">
            ¥{{ row.bonus }}
          </template>
        </el-table-column>
        <el-table-column prop="deduction" label="扣款" width="100">
          <template #default="{ row }">
            ¥{{ row.deduction }}
          </template>
        </el-table-column>
        <el-table-column prop="netSalary" label="实发工资" width="120">
          <template #default="{ row }">
            <span style="color: #67c23a; font-weight: bold">¥{{ row.netSalary }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="发放日期" width="120" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑薪资' : '新增薪资'" width="500px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="员工ID" prop="empId">
          <el-input v-model="formData.empId" type="number" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="薪资月份" prop="salaryMonth">
          <el-date-picker v-model="formData.salaryMonth" type="month" placeholder="请选择" style="width: 100%" value-format="YYYY-MM" />
        </el-form-item>
        <el-form-item label="基本工资" prop="basicSalary">
          <el-input-number v-model="formData.basicSalary" :min="0" :step="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="奖金" prop="bonus">
          <el-input-number v-model="formData.bonus" :min="0" :step="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="扣款" prop="deduction">
          <el-input-number v-model="formData.deduction" :min="0" :step="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="实发工资">
          <span style="font-size: 16px; font-weight: bold; color: #67C23A;">¥{{ computedNetSalary.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="发放日期" prop="payTime">
          <el-date-picker v-model="formData.payTime" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSalaryList, createSalary, updateSalary, deleteSalary } from '@/api/salary'

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const listLoading = ref(false)
const formRef = ref(null)

const queryParams = reactive({ page: 1, size: 10, empId: null, salaryMonth: '' })

const handleSearch = () => {
  queryParams.page = 1
  getList()
}

const handleReset = () => {
  queryParams.empId = null
  queryParams.salaryMonth = ''
  queryParams.page = 1
  getList()
}

const formData = reactive({
  id: null,
  empId: null,
  salaryMonth: '',
  basicSalary: 0,
  bonus: 0,
  deduction: 0,
  netSalary: 0,
  payTime: '',
  remark: ''
})

const computedNetSalary = computed(() => {
  return (Number(formData.basicSalary) || 0) + (Number(formData.bonus) || 0) - (Number(formData.deduction) || 0)
})

const formRules = {
  empId: [{ required: true, message: '请输入员工ID', trigger: 'blur' }],
  salaryMonth: [{ required: true, message: '请选择薪资月份', trigger: 'change' }],
  basicSalary: [{ required: true, message: '请输入基本工资', trigger: 'blur' }]
}

const getList = async () => {
  listLoading.value = true
  try {
    const res = await getSalaryList(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('获取薪资列表失败')
  } finally {
    listLoading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该薪资记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSalary(row.id)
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
    if (isEdit.value) {
      await updateSalary({ ...formData, netSalary: computedNetSalary.value })
      ElMessage.success('更新成功')
    } else {
      await createSalary({ ...formData, netSalary: computedNetSalary.value })
      ElMessage.success('创建成功')
    }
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
  formData.salaryMonth = ''
  formData.basicSalary = 0
  formData.bonus = 0
  formData.deduction = 0
  formData.netSalary = 0
  formData.payTime = ''
  formData.remark = ''
  formRef.value?.resetFields()
}

onMounted(() => { getList() })
</script>

<style scoped>
.page-container { height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
:deep(.el-pagination) { display: flex; }
</style>