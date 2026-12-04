<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>员工列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增员工
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryParams">
        <el-form-item label="员工姓名">
          <el-input v-model="queryParams.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="queryParams.deptId" placeholder="请选择" clearable>
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getEmployeeList">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border style="width: 100%" v-loading="listLoading">
        <el-table-column prop="empNo" label="员工工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === '男' ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column label="绑定账号" width="150">
          <template #default="{ row }">
            <template v-if="row.userId">
              <el-tag type="success" size="small" style="margin-right:4px">{{ row.username || '已绑定' }}</el-tag>
              <el-button type="danger" link size="small" @click="handleUnbind(row)">解绑</el-button>
            </template>
            <template v-else>
              <el-button type="primary" link size="small" @click="handleBind(row)">绑定账号</el-button>
            </template>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getEmployeeList"
        @current-change="getEmployeeList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑员工' : '新增员工'"
      width="500px"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="员工工号" prop="empNo">
          <el-input v-model="formData.empNo" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="formData.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-select v-model="formData.deptId" placeholder="请选择" style="width: 100%">
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="formData.position" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="formData.entryDate" type="date" placeholder="请选择" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">在职</el-radio>
            <el-radio :label="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bindDialogVisible" title="绑定系统账号" width="400px">
      <el-form label-width="80px">
        <el-form-item label="绑定员工">
          <span>{{ bindingEmployee?.name }}（{{ bindingEmployee?.empNo }}）</span>
        </el-form-item>
        <el-form-item label="选择账号">
          <el-select v-model="selectedUserId" placeholder="请选择系统账号" style="width: 100%">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="`${user.username}（${user.name || '-'}）`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBindSubmit">确定绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeList as getListApi, createEmployee, updateEmployee, deleteEmployee, bindUser, unwrapUser } from '@/api/employee'
import { getDepartmentList } from '@/api/department'
import { getUserList } from '@/api/user'

const tableData = ref([])
const total = ref(0)
const departments = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const listLoading = ref(false)
const formRef = ref(null)
const bindDialogVisible = ref(false)
const bindingEmployee = ref(null)
const selectedUserId = ref(null)
const userList = ref([])

const queryParams = reactive({
  page: 1,
  size: 10,
  name: '',
  deptId: null
})

const formData = reactive({
  id: null,
  empNo: '',
  name: '',
  gender: '男',
  phone: '',
  email: '',
  deptId: null,
  position: '',
  entryDate: '',
  status: 1
})

const formRules = {
  empNo: [{ required: true, message: '请输入员工工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }]
}

const getEmployeeList = async () => {
  listLoading.value = true
  try {
    const res = await getListApi(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('获取员工列表失败')
  } finally {
    listLoading.value = false
  }
}

const resetQuery = () => {
  queryParams.name = ''
  queryParams.deptId = null
  queryParams.page = 1
  getEmployeeList()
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
    await ElMessageBox.confirm(`确定要删除员工 ${row.name} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteEmployee(row.id)
    ElMessage.success('删除成功')
    getEmployeeList()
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
      await updateEmployee(formData)
      ElMessage.success('更新成功')
    } else {
      await createEmployee(formData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    getEmployeeList()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const resetForm = () => {
  formData.id = null
  formData.empNo = ''
  formData.name = ''
  formData.gender = '男'
  formData.phone = ''
  formData.email = ''
  formData.deptId = null
  formData.position = ''
  formData.entryDate = ''
  formData.status = 1
  formRef.value?.resetFields()
}

const handleBind = async (row) => {
  bindingEmployee.value = row
  selectedUserId.value = null
  try {
    const res = await getUserList()
    userList.value = res.data || []
  } catch {
    userList.value = []
  }
  bindDialogVisible.value = true
}

const handleBindSubmit = async () => {
  if (!selectedUserId.value) {
    ElMessage.warning('请选择系统账号')
    return
  }
  try {
    const res = await bindUser(bindingEmployee.value.id, selectedUserId.value)
    ElMessage.success(res.data || '操作成功')
    bindDialogVisible.value = false
    getEmployeeList()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '绑定失败')
  }
}

const handleUnbind = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要解绑 ${row.name} 的系统账号吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await unwrapUser(row.id)
    ElMessage.success('解绑成功')
    getEmployeeList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const loadDepartments = async () => {
  try {
    const res = await getDepartmentList()
    departments.value = res.data || []
  } catch (error) {
    ElMessage.error('加载部门列表失败')
  }
}

onMounted(() => {
  loadDepartments()
  getEmployeeList()
})
</script>

<style scoped>
.page-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.el-pagination) {
  display: flex;
}
</style>
