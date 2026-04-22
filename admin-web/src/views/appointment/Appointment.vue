<template>
  <div class="appointment-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>预约管理</h2>
      <el-button type="primary" @click="handleAddAppointment">新增预约</el-button>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会员姓名">
          <el-input v-model="searchForm.memberName" placeholder="请输入会员姓名" clearable />
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="searchForm.employeeName" placeholder="请输入员工姓名" clearable />
        </el-form-item>
        <el-form-item label="预约状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预约列表 -->
    <el-card class="table-card">
      <el-table :data="appointmentList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="预约ID" width="80" />
        <el-table-column prop="memberName" label="会员姓名" />
        <el-table-column prop="employeeName" label="员工姓名">
          <template #default="scope">
            {{ getEmployeeName(scope.row.employeeId) }}
          </template>
        </el-table-column>
        <el-table-column prop="serviceName" label="服务项目">
          <template #default="scope">
            {{ getServiceName(scope.row.serviceId) }}
          </template>
        </el-table-column>
        <el-table-column prop="appointmentTime" label="预约时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑预约对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="appointmentFormRef"
        :model="appointmentForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="会员" prop="memberId">
          <el-select
            v-model="appointmentForm.memberId"
            placeholder="请选择会员"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="member in memberList"
              :key="member.id"
              :label="member.name"
              :value="member.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="员工" prop="employeeId">
          <el-select
            v-model="appointmentForm.employeeId"
            placeholder="请选择员工"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="employee in employeeList"
              :key="employee.id"
              :label="employee.name"
              :value="employee.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="服务项目" prop="serviceId">
          <el-select
            v-model="appointmentForm.serviceId"
            placeholder="请选择服务项目"
            style="width: 100%"
          >
            <el-option
              v-for="service in serviceList"
              :key="service.id"
              :label="service.name"
              :value="service.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="请选择预约时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="可用时间段" v-if="availableTimeSlots.length > 0">
          <el-select
            v-model="selectedTimeSlot"
            placeholder="请选择时间段"
            style="width: 100%"
            @change="handleTimeSlotSelect"
          >
            <el-option
              v-for="timeSlot in availableTimeSlots"
              :key="timeSlot"
              :label="timeSlot"
              :value="timeSlot"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="appointmentForm.status"
            placeholder="请选择状态"
            style="width: 100%"
          >
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="appointmentForm.remark"
            type="textarea"
            placeholder="请输入备注信息"
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Appointment } from '@/services/appointment'
import AppointmentService from '@/services/appointment'
import MemberService from '@/services/member'
import EmployeeService from '@/services/employee'
import ServiceService, { ServiceItem } from '@/services/service'

// 响应式数据
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const appointmentFormRef = ref<FormInstance>()

// 搜索表单
const searchForm = reactive({
  memberName: '',
  employeeName: '',
  status: null as number | null,
  dateRange: null as string[] | null
})

// 分页数据
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 预约列表
const appointmentList = ref<Appointment[]>([])

// 会员列表
const memberList = ref<any[]>([])

// 员工列表
const employeeList = ref<any[]>([])

// 服务列表
const serviceList = ref<ServiceItem[]>([])

// 可用时间段
const availableTimeSlots = ref<string[]>([])

// 选中的时间段
const selectedTimeSlot = ref('')

// 预约表单
const appointmentForm = reactive({
  id: null as number | null,
  memberId: null as number | null,
  employeeId: null as number | null,
  serviceId: null as number | null,
  appointmentTime: '',
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = computed(() => {
  return {
    memberId: [
      { required: true, message: '请选择会员', trigger: 'change' }
    ],
    employeeId: [
      { required: true, message: '请选择员工', trigger: 'change' }
    ],
    serviceId: [
      { required: true, message: '请选择服务项目', trigger: 'change' }
    ],
    appointmentTime: [
      { required: true, message: '请选择预约时间', trigger: 'change' }
    ],
    status: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ]
  }
})

// 获取预约列表
const fetchAppointmentList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.currentPage,
      size: pagination.pageSize,
      memberName: searchForm.memberName || undefined,
      employeeName: searchForm.employeeName || undefined,
      status: searchForm.status || undefined,
      startDate: searchForm.dateRange?.[0] || undefined,
      endDate: searchForm.dateRange?.[1] || undefined
    }

    const response = await AppointmentService.getAppointments(params)
    appointmentList.value = response.list
    pagination.total = response.total
  } catch (error) {
    console.error('获取预约列表失败:', error)
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

// 获取会员列表
const fetchMemberList = async () => {
  try {
    const response = await MemberService.getMemberList({ page: 1, size: 1000 })
    // 处理可能的响应格式差异
    memberList.value = response.list || response.data?.records || response || []
  } catch (error) {
    console.error('获取会员列表失败:', error)
    ElMessage.error('获取会员列表失败')
  }
}

// 获取员工列表
const fetchEmployeeList = async () => {
  try {
    const response = await EmployeeService.getEmployees({ page: 1, size: 1000 })
    // 处理可能的响应格式差异
    employeeList.value = response.list || response.data?.records || response || []
  } catch (error) {
    console.error('获取员工列表失败:', error)
    ElMessage.error('获取员工列表失败')
  }
}

// 获取服务列表
const fetchServiceList = async () => {
  try {
    const response = await ServiceService.getServiceItems({ page: 1, size: 1000 })
    // 处理可能的响应格式差异
    serviceList.value = response.list || response || []
  } catch (error) {
    console.error('获取服务列表失败:', error)
    ElMessage.error('获取服务列表失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchAppointmentList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.memberName = ''
  searchForm.employeeName = ''
  searchForm.status = null
  searchForm.dateRange = null
  pagination.currentPage = 1
  fetchAppointmentList()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchAppointmentList()
}

// 当前页变化
const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  fetchAppointmentList()
}

// 新增预约
const handleAddAppointment = () => {
  dialogTitle.value = '新增预约'
  dialogVisible.value = true
  resetForm()
}

// 编辑预约
const handleEdit = (row: Appointment) => {
  dialogTitle.value = '编辑预约'
  dialogVisible.value = true
  Object.assign(appointmentForm, {
    id: row.id,
    memberId: row.memberId,
    employeeId: row.employeeId, // 使用employeeId字段，与后端实体类一致
    serviceId: row.serviceId,
    appointmentTime: formatDateTime(row.appointmentTime),
    status: row.status,
    remark: row.remark || '' // 使用remark字段，与后端实体类一致
  })
}

// 删除预约
const handleDelete = (row: Appointment) => {
  ElMessageBox.confirm('确定要删除该预约吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await AppointmentService.deleteAppointment(row.id || 0)
        ElMessage.success('删除成功')
        fetchAppointmentList()
      } catch (error) {
        console.error('删除预约失败:', error)
        ElMessage.error('删除预约失败')
      }
    })
    .catch(() => {
      // 用户取消删除
    })
}

// 提交表单
const handleSubmit = async () => {
  if (!appointmentFormRef.value) return

  try {
    await appointmentFormRef.value.validate()
    submitLoading.value = true

    // 确保预约时间包含完整的时间段信息
    if (selectedTimeSlot.value && appointmentForm.appointmentTime) {
      const date = appointmentForm.appointmentTime.split(' ')[0]
      appointmentForm.appointmentTime = `${date} ${selectedTimeSlot.value}:00`
    }

    const appointmentData = {
      memberId: appointmentForm.memberId,
      employeeId: appointmentForm.employeeId, // 使用employeeId字段，与后端实体类一致
      serviceId: appointmentForm.serviceId,
      appointmentTime: appointmentForm.appointmentTime,
      status: appointmentForm.status,
      remark: appointmentForm.remark // 使用remark字段，与后端实体类一致
    }

    if (appointmentForm.id) {
      // 编辑预约
      await AppointmentService.updateAppointment({
        ...appointmentData,
        id: appointmentForm.id
      })
      ElMessage.success('更新预约成功')
    } else {
      // 新增预约
      await AppointmentService.createAppointment(appointmentData)
      ElMessage.success('新增预约成功')
    }

    dialogVisible.value = false
    fetchAppointmentList()
  } catch (error) {
    console.error('提交预约失败:', error)
    ElMessage.error('提交预约失败')
  } finally {
    submitLoading.value = false
  }
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 重置表单
const resetForm = () => {
  appointmentForm.id = null
  appointmentForm.memberId = null
  appointmentForm.employeeId = null
  appointmentForm.serviceId = null
  appointmentForm.appointmentTime = ''
  appointmentForm.status = 1
  appointmentForm.remark = ''
  availableTimeSlots.value = []
  selectedTimeSlot.value = ''
  
  if (appointmentFormRef.value) {
    appointmentFormRef.value.resetFields()
  }
}

// 处理日期变化
const handleDateChange = async () => {
  if (appointmentForm.employeeId && appointmentForm.appointmentTime) {
    // 提取日期部分
    const date = appointmentForm.appointmentTime.split(' ')[0]
    try {
      availableTimeSlots.value = await AppointmentService.getStaffAvailableTime(
        appointmentForm.employeeId, 
        date
      )
    } catch (error) {
      console.error('获取可用时间段失败:', error)
      availableTimeSlots.value = []
      ElMessage.error('获取可用时间段失败')
    }
  } else {
    availableTimeSlots.value = []
    selectedTimeSlot.value = ''
  }
}

// 处理时间段选择
const handleTimeSlotSelect = () => {
  if (selectedTimeSlot.value && appointmentForm.appointmentTime) {
    // 将选中的时间段合并到预约时间中
    const date = appointmentForm.appointmentTime.split(' ')[0]
    appointmentForm.appointmentTime = `${date} ${selectedTimeSlot.value}:00`
  }
}

// 格式化日期时间
const formatDateTime = (date: Date | string) => {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 获取状态类型
const getStatusType = (status: number) => {
  switch (status) {
    case 1: return 'warning'
    case 2: return 'primary'
    case 3: return 'success'
    case 4: return 'danger'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: number) => {
  switch (status) {
    case 1: return '待确认'
    case 2: return '已确认'
    case 3: return '已完成'
    case 4: return '已取消'
    default: return '未知'
  }
}

// 获取员工姓名
const getEmployeeName = (employeeId: number) => {
  const employee = employeeList.value.find(e => e.id === employeeId)
  return employee ? employee.name : '未知员工'
}

// 获取服务名称
const getServiceName = (serviceId: number) => {
  const service = serviceList.value.find(s => s.id === serviceId)
  return service ? service.name : '未知服务'
}

// 初始化
onMounted(() => {
  fetchAppointmentList()
  fetchMemberList()
  fetchEmployeeList()
  fetchServiceList()
})
</script>

<style scoped>
.appointment-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.filter-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>