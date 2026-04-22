<template>
  <div class="staff-management">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>员工管理</h2>
      <el-button type="primary" @click="handleAdd">添加员工</el-button>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入员工姓名" clearable />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="searchForm.employeeId" placeholder="请输入工号" clearable />
        </el-form-item>
        <el-form-item label="职位">
          <el-select v-model="searchForm.position" placeholder="请选择职位" clearable>
            <el-option label="发型师" value="发型师" />
            <el-option label="助理" value="助理" />
            <el-option label="前台" value="前台" />
            <el-option label="店长" value="店长" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="在职" value="1" />
            <el-option label="离职" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 员工列表 -->
    <el-table
      v-loading="loading"
      :data="staffList"
      border
      style="width: 100%"
    >
      <el-table-column prop="employeeId" label="工号" width="120" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="150" />
      <el-table-column prop="position" label="职位" width="120" />
      <el-table-column prop="hireDate" label="入职日期" width="150">
        <template #default="scope">
          {{ formatDate(scope.row.hireDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="salary" label="基本工资" width="120">
        <template #default="scope">
          ¥{{ scope.row.salary }}
        </template>
      </el-table-column>
      <el-table-column prop="commission" label="提成比例" width="120">
        <template #default="scope">
          {{ scope.row.commission }}%
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '在职' : '离职' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button
            size="small"
            type="primary"
            link
            @click="handleView(scope.row)"
          >
            查看
          </el-button>
          <el-button
            size="small"
            type="primary"
            link
            @click="handleEdit(scope.row)"
          >
            编辑
          </el-button>
          <el-button
            size="small"
            type="danger"
            link
            @click="handleDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 添加/编辑员工对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加员工' : '编辑员工'"
      width="600px"
    >
      <el-form
        ref="staffFormRef"
        :model="staffForm"
        :rules="staffFormRules"
        label-width="100px"
      >
        <el-form-item label="工号" prop="employeeId">
          <el-input v-model="staffForm.employeeId" placeholder="请输入工号" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="staffForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="staffForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-select v-model="staffForm.position" placeholder="请选择职位">
            <el-option label="发型师" value="发型师" />
            <el-option label="助理" value="助理" />
            <el-option label="前台" value="前台" />
            <el-option label="店长" value="店长" />
          </el-select>
        </el-form-item>
        <el-form-item label="入职日期" prop="hireDate">
          <el-date-picker
            v-model="staffForm.hireDate"
            type="date"
            placeholder="选择入职日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="基本工资" prop="salary">
          <el-input-number
            v-model="staffForm.salary"
            :min="0"
            :precision="2"
            placeholder="请输入基本工资"
          />
        </el-form-item>
        <el-form-item label="提成比例" prop="commission">
          <el-input-number
            v-model="staffForm.commission"
            :min="0"
            :max="100"
            :precision="2"
            placeholder="请输入提成比例"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="staffForm.status">
            <el-radio :label="1">在职</el-radio>
            <el-radio :label="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="staffForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看员工详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="员工详情"
      width="600px"
    >
      <div class="staff-detail" v-if="currentStaff">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工号">{{ currentStaff.employeeId }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ currentStaff.name }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentStaff.phone }}</el-descriptions-item>
          <el-descriptions-item label="职位">{{ currentStaff.position }}</el-descriptions-item>
          <el-descriptions-item label="入职日期">{{ formatDate(currentStaff.hireDate) }}</el-descriptions-item>
          <el-descriptions-item label="基本工资">¥{{ currentStaff.salary }}</el-descriptions-item>
          <el-descriptions-item label="提成比例">{{ currentStaff.commission }}%</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentStaff.status === 1 ? 'success' : 'danger'">
              {{ currentStaff.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentStaff.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getStaffList, 
  getStaffDetail, 
  addStaff, 
  updateStaff, 
  deleteStaff 
} from '@/services/staff'

// 日期格式化函数
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 加载状态
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  name: '',
  employeeId: '',
  position: '',
  status: ''
})

// 员工列表
const staffList = ref([])

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框状态
const dialogVisible = ref(false)
const dialogType = ref('add') // 'add' 或 'edit'
const viewDialogVisible = ref(false)
const currentStaff = ref(null)

// 员工表单
const staffFormRef = ref(null)
const staffForm = reactive({
  id: null,
  employeeId: '',
  name: '',
  phone: '',
  position: '',
  hireDate: '',
  salary: 0,
  commission: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const staffFormRules = {
  employeeId: [
    { required: true, message: '请输入工号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3456789]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  position: [
    { required: true, message: '请选择职位', trigger: 'change' }
  ],
  hireDate: [
    { required: true, message: '请选择入职日期', trigger: 'change' }
  ],
  salary: [
    { required: true, message: '请输入基本工资', trigger: 'blur' }
  ],
  commission: [
    { required: true, message: '请输入提成比例', trigger: 'blur' }
  ]
}

// 获取员工列表
const getStaffListData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    // 将状态字符串转换为数字
    if (params.status !== '') {
      params.status = parseInt(params.status)
    }
    
    const response = await getStaffList(params)
    
    if (response.code === 200) {
      staffList.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取员工列表失败')
    }
  } catch (error) {
    console.error('获取员工列表失败:', error)
    ElMessage.error('获取员工列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  getStaffListData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    name: '',
    employeeId: '',
    position: '',
    status: ''
  })
  pagination.page = 1
  getStaffListData()
}

// 添加员工
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  resetForm()
}

// 编辑员工
const handleEdit = async (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  
  try {
    const response = await getStaffDetail(row.id)
    if (response.code === 200) {
      Object.assign(staffForm, response.data)
    } else {
      ElMessage.error(response.message || '获取员工详情失败')
    }
  } catch (error) {
    console.error('获取员工详情失败:', error)
    ElMessage.error('获取员工详情失败')
    Object.assign(staffForm, { ...row })
  }
}

// 查看员工详情
const handleView = async (row) => {
  try {
    const response = await getStaffDetail(row.id)
    if (response.code === 200) {
      currentStaff.value = response.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取员工详情失败')
    }
  } catch (error) {
    console.error('获取员工详情失败:', error)
    ElMessage.error('获取员工详情失败')
    currentStaff.value = { ...row }
    viewDialogVisible.value = true
  }
}

// 删除员工
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除员工"${row.name}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await deleteStaff(row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        getStaffListData()
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      console.error('删除员工失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 提交表单
const handleSubmit = () => {
  staffFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (dialogType.value === 'add') {
          response = await addStaff(staffForm)
        } else {
          response = await updateStaff(staffForm.id, staffForm)
        }
        
        if (response.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '编辑成功')
          dialogVisible.value = false
          getStaffListData()
        } else {
          ElMessage.error(response.message || '提交失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  staffFormRef.value?.resetFields()
  Object.assign(staffForm, {
    id: null,
    employeeId: '',
    name: '',
    phone: '',
    position: '',
    hireDate: '',
    salary: 0,
    commission: 0,
    status: 1,
    remark: ''
  })
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  getStaffListData()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.page = page
  getStaffListData()
}

// 初始化
onMounted(() => {
  getStaffListData()
})
</script>

<style scoped>
.staff-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-filter {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.staff-detail {
  margin: 20px 0;
}

.dialog-footer {
  text-align: right;
}
</style>