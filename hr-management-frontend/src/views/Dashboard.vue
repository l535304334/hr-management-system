<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/employee')">
          <div class="card-content">
            <div class="icon-wrapper" style="background: #409EFF">
              <el-icon :size="40"><User /></el-icon>
            </div>
            <div class="info">
              <h3>{{ stats.employeeCount }}</h3>
              <p>员工总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/attendance')">
          <div class="card-content">
            <div class="icon-wrapper" style="background: #67C23A">
              <el-icon :size="40"><Timer /></el-icon>
            </div>
            <div class="info">
              <h3>{{ stats.attendanceCount }}</h3>
              <p>今日考勤</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/salary')">
          <div class="card-content">
            <div class="icon-wrapper" style="background: #E6A23C">
              <el-icon :size="40"><Money /></el-icon>
            </div>
            <div class="info">
              <h3>¥{{ stats.totalSalary }}</h3>
              <p>本月薪资</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/approvals')">
          <div class="card-content">
            <div class="icon-wrapper" style="background: #F56C6C">
              <el-icon :size="40"><Tickets /></el-icon>
            </div>
            <div class="info">
              <h3>{{ stats.leaveCount }}</h3>
              <p>审批</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>员工结构分布</span>
            </div>
          </template>
          <div ref="employeeChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>考勤月度统计</span>
            </div>
          </template>
          <div ref="attendanceChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>员工状态分布</span>
            </div>
          </template>
          <div ref="salaryChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getEmployeeStats, getAttendanceStats, getSalaryStats, getOverviewStats } from '@/api/stats'

const router = useRouter()
const employeeChart = ref(null)
const attendanceChart = ref(null)
const salaryChart = ref(null)
let employeeChartInstance = null
let attendanceChartInstance = null
let salaryChartInstance = null

const stats = reactive({
  employeeCount: '--',
  attendanceCount: '--',
  totalSalary: '--',
  leaveCount: '--'
})

const initEmployeeChart = (data) => {
  if (!employeeChart.value) return
  if (employeeChartInstance) employeeChartInstance.dispose()
  employeeChartInstance = echarts.init(employeeChart.value)

  let pieData = []
  if (data?.deptDistribution) {
    pieData = Object.entries(data.deptDistribution).map(([deptName, count]) => ({
      value: count,
      name: deptName
    }))
  }
  if (pieData.length === 0) {
    pieData = [{ value: 0, name: '暂无数据' }]
  }

  employeeChartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [{
      name: '部门分布',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true },
      data: pieData
    }]
  })
}

const initAttendanceChart = (data) => {
  if (!attendanceChart.value) return
  if (attendanceChartInstance) attendanceChartInstance.dispose()
  attendanceChartInstance = echarts.init(attendanceChart.value)

  const total = data?.totalAttendance ?? 0
  const late = data?.lateCount ?? 0
  const early = data?.earlyLeaveCount ?? 0
  const normal = data?.normalCount ?? 0

  attendanceChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['正常', '迟到', '早退', '出勤总数']
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '考勤统计',
      type: 'bar',
      data: [
        { value: normal, itemStyle: { color: '#67C23A' } },
        { value: late, itemStyle: { color: '#E6A23C' } },
        { value: early, itemStyle: { color: '#F56C6C' } },
        { value: total, itemStyle: { color: '#409EFF' } }
      ]
    }]
  })
}

const initSalaryChart = (data) => {
  if (!salaryChart.value) return
  if (salaryChartInstance) salaryChartInstance.dispose()
  salaryChartInstance = echarts.init(salaryChart.value)

  const basic = data?.totalBasicSalary ?? 0
  const bonus = data?.totalBonus ?? 0
  const deduction = data?.totalDeduction ?? 0
  const net = data?.totalNetSalary ?? 0

  salaryChartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [{
      name: '薪资构成',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}: ¥{c}' },
      data: [
        { value: basic, name: '基本工资' },
        { value: bonus, name: '奖金' },
        { value: deduction, name: '扣款' },
        { value: net, name: '实发合计' }
      ]
    }]
  })
}

const loadData = async () => {
  try {
    const now = new Date()
    const [employeeData, attendanceData, salaryData, overviewData] = await Promise.all([
      getEmployeeStats(),
      getAttendanceStats(now.getFullYear(), now.getMonth() + 1),
      getSalaryStats(now.getFullYear()),
      getOverviewStats()
    ])

    stats.employeeCount = employeeData?.data?.totalCount ?? '--'
    stats.attendanceCount = overviewData?.data?.todayAttendance ?? '--'
    stats.totalSalary = overviewData?.data?.monthlySalary ?? '--'
    stats.leaveCount = overviewData?.data?.pendingLeave ?? '--'

    initEmployeeChart(employeeData?.data)
    initAttendanceChart(attendanceData?.data)
    initSalaryChart(salaryData?.data)
  } catch (error) {
    ElMessage.error('仪表盘数据加载失败')
    initEmployeeChart({})
    initAttendanceChart({})
    initSalaryChart({})
  }
}

const handleResize = () => {
  employeeChartInstance?.resize()
  attendanceChartInstance?.resize()
  salaryChartInstance?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  employeeChartInstance?.dispose()
  attendanceChartInstance?.dispose()
  salaryChartInstance?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.card-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.icon-wrapper {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.info h3 {
  font-size: 32px;
  margin: 0;
  color: #333;
}

.info p {
  margin: 5px 0 0 0;
  color: #999;
  font-size: 14px;
}

.charts {
  margin-top: 20px;
}

.chart-container {
  height: 350px;
}

.card-header {
  font-weight: bold;
  color: #333;
}
</style>
