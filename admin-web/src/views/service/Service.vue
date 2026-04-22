<template>
    <div class="service-container">
      <h2 class="title">服务管理</h2>
      
      <!-- 标签页切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 服务类别管理 -->
        <el-tab-pane label="服务类别" name="category">
          <div class="action-bar">
            <el-button type="primary" @click="showCategoryDialog">
              <i class="el-icon-plus"></i> 添加服务类别
            </el-button>
          </div>
          
          <div class="card">
            <el-table
              v-loading="categoryLoading"
              :data="categories"
              style="width: 100%"
              border
            >
              <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
              <el-table-column prop="name" label="类别名称" min-width="150"></el-table-column>
              <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
              <el-table-column prop="sortOrder" label="排序" width="100" align="center"></el-table-column>
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-tag :type="getCategoryStatusType(scope.row.status)">
                    {{ getCategoryStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" align="center">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="showEditCategoryDialog(scope.row)">
                    编辑
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="handleDeleteCategory(scope.row.id)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <!-- 服务项目管理 -->
        <el-tab-pane label="服务项目" name="item">
          <div class="action-bar">
            <el-button type="primary" @click="showServiceDialog">
              <i class="el-icon-plus"></i> 添加服务项目
            </el-button>
            
            <el-select
              v-model="serviceFilter.categoryId"
              placeholder="筛选类别"
              style="width: 150px; margin-left: 10px"
            >
              <el-option label="全部" value=""></el-option>
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              ></el-option>
            </el-select>
          </div>
          
          <div class="card">
            <el-table
              v-loading="serviceLoading"
              :data="filteredServices"
              style="width: 100%"
              border
            >
              <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
              <el-table-column prop="name" label="服务名称" min-width="150"></el-table-column>
              <el-table-column prop="categoryId" label="所属类别" width="150" align="center">
                <template #default="scope">
                  {{ getCategoryName(scope.row.categoryId) }}
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
              <el-table-column prop="price" label="价格" width="100" align="center">
                <template #default="scope">
                  <span>¥{{ scope.row.price.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长" width="100" align="center">
                <template #default="scope">
                  <span>{{ scope.row.duration }}分钟</span>
                </template>
              </el-table-column>
              <el-table-column prop="sortOrder" label="排序" width="100" align="center"></el-table-column>
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="scope">
                  <el-switch
                    v-model="scope.row.status"
                    :active-value="1"
                    :inactive-value="0"
                    @change="updateServiceStatus(scope.row.id, scope.row.status)"
                  >
                  </el-switch>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" align="center">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="showEditServiceDialog(scope.row)">
                    编辑
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="handleDeleteService(scope.row.id)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
      
      <!-- 服务类别对话框 -->
      <el-dialog
        v-model="categoryDialogVisible"
        :title="categoryDialogTitle"
        width="50%"
        @close="resetCategoryForm"
      >
        <el-form
          ref="categoryFormRef"
          :model="categoryForm"
          :rules="categoryFormRules"
          label-width="120px"
        >
          <el-form-item label="类别名称" prop="name">
            <el-input v-model="categoryForm.name" placeholder="请输入服务类别名称"></el-input>
          </el-form-item>
          
          <el-form-item label="描述" prop="description">
            <el-input 
              v-model="categoryForm.description" 
              type="textarea" 
              rows="3"
              placeholder="请输入服务类别描述"
            ></el-input>
          </el-form-item>
          
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number 
              v-model="categoryForm.sortOrder" 
              :min="1" 
              :step="1"
              placeholder="请输入排序值"
            ></el-input-number>
          </el-form-item>
          
          <el-form-item label="状态" prop="status">
            <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-form-item>
        </el-form>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="categoryDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitCategoryForm">确定</el-button>
          </span>
        </template>
      </el-dialog>
      
      <!-- 服务项目对话框 -->
      <el-dialog
        v-model="serviceDialogVisible"
        :title="serviceDialogTitle"
        width="50%"
        @close="resetServiceForm"
      >
        <el-form
          ref="serviceFormRef"
          :model="serviceForm"
          :rules="serviceFormRules"
          label-width="120px"
        >
          <el-form-item label="服务名称" prop="name">
            <el-input v-model="serviceForm.name" placeholder="请输入服务项目名称"></el-input>
          </el-form-item>
          
          <el-form-item label="所属类别" prop="categoryId">
            <el-select v-model="serviceForm.categoryId" placeholder="请选择服务类别">
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              ></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="描述" prop="description">
            <el-input 
              v-model="serviceForm.description" 
              type="textarea" 
              rows="3"
              placeholder="请输入服务项目描述"
            ></el-input>
          </el-form-item>
          
          <el-form-item label="价格" prop="price">
            <el-input-number 
              v-model="serviceForm.price" 
              :min="0.01" 
              :step="0.01"
              :precision="2"
              placeholder="请输入服务价格"
            >
              <template #prefix>¥</template>
            </el-input-number>
          </el-form-item>
          
          <el-form-item label="时长(分钟)" prop="duration">
            <el-input-number 
              v-model="serviceForm.duration" 
              :min="1" 
              :step="1"
              placeholder="请输入服务时长"
            >
              <template #suffix>分钟</template>
            </el-input-number>
          </el-form-item>
          
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number 
              v-model="serviceForm.sortOrder" 
              :min="1" 
              :step="1"
              placeholder="请输入排序值"
            ></el-input-number>
          </el-form-item>
          
          <el-form-item label="状态" prop="status">
            <el-switch v-model="serviceForm.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-form-item>
        </el-form>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="serviceDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitServiceForm">确定</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import serviceService from '@/services/service'
import type { ServiceCategory, ServiceItem } from '@/services/service'

// 激活的标签页
const activeTab = ref('category')

// 服务类别相关
const categories = ref<ServiceCategory[]>([])
const categoryLoading = ref(false)
const categoryDialogVisible = ref(false)
const categoryDialogTitle = ref('添加服务类别')
const categoryFormRef = ref()

// 服务类别表单
const categoryForm = ref<ServiceCategory>({
  id: undefined,
  name: '',
  description: '',
  sortOrder: 1,
  status: 1
})

// 服务类别表单验证规则
const categoryFormRules = {
  name: [
    { required: true, message: '请输入服务类别名称', trigger: 'blur' },
    { min: 2, max: 50, message: '服务类别名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序值', trigger: 'blur' },
    { type: 'number', min: 1, message: '排序值必须大于 0', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 服务项目相关
const services = ref<ServiceItem[]>([])
const serviceLoading = ref(false)
const serviceDialogVisible = ref(false)
const serviceDialogTitle = ref('添加服务项目')
const serviceFormRef = ref()

// 服务项目筛选
const serviceFilter = ref({
  categoryId: ''
})

// 服务项目表单
const serviceForm = ref<ServiceItem>({
  id: undefined,
  categoryId: 0,
  name: '',
  description: '',
  price: 0,
  duration: 30,
  staffId: undefined,
  status: 1,
  sortOrder: 1
})

// 服务项目表单验证规则
const serviceFormRules = {
  name: [
    { required: true, message: '请输入服务项目名称', trigger: 'blur' },
    { min: 2, max: 50, message: '服务项目名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择服务类别', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入服务价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '服务价格必须大于 0', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入服务时长', trigger: 'blur' },
    { type: 'number', min: 1, message: '服务时长必须大于 0', trigger: 'blur' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序值', trigger: 'blur' },
    { type: 'number', min: 1, message: '排序值必须大于 0', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 根据筛选条件过滤服务项目
const filteredServices = computed(() => {
  if (!serviceFilter.value.categoryId) {
    return services.value
  }
  return services.value.filter(item => item.categoryId === Number(serviceFilter.value.categoryId))
})

// 加载服务类别
const loadCategories = async () => {
  try {
    categoryLoading.value = true
    const data = await serviceService.getCategories()
    categories.value = data
  } catch (error) {
    ElMessage.error('加载服务类别失败')
    console.error('Failed to load categories:', error)
  } finally {
    categoryLoading.value = false
  }
}

// 加载服务项目
const loadServices = async () => {
  try {
    serviceLoading.value = true
    const response = await serviceService.getServiceItems()
    // 只使用返回值中的list部分，因为表格需要的是数组格式
    services.value = response.list
  } catch (error) {
    ElMessage.error('加载服务项目失败')
    console.error('Failed to load services:', error)
  } finally {
    serviceLoading.value = false
  }
}

// 标签页切换处理
const handleTabChange = (tabName: string) => {
  if (tabName === 'item') {
    loadServices()
  }
}

// 根据类别ID获取类别名称
const getCategoryName = (categoryId: number) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.name : '未知类别'
}

// 根据服务类别状态值获取对应的标签类型
const getCategoryStatusType = (status: number) => {
  switch (status) {
    case 1:
      return 'success'
    case 0:
      return 'danger'
    case 2:
      return 'warning'
    default:
      return 'info'
  }
}

// 根据服务类别状态值获取对应的文本
const getCategoryStatusText = (status: number) => {
  switch (status) {
    case 1:
      return '启用'
    case 0:
      return '禁用'
    case 2:
      return '审核中'
    default:
      return '未知状态'
  }
}

// 根据服务项目状态值获取对应的标签类型
const getServiceStatusType = (status: number) => {
  switch (status) {
    case 1:
      return 'success'
    case 0:
      return 'danger'
    case 2:
      return 'warning'
    default:
      return 'info'
  }
}

// 根据服务项目状态值获取对应的文本
const getServiceStatusText = (status: number) => {
  switch (status) {
    case 1:
      return '上架'
    case 0:
      return '下架'
    case 2:
      return '审核中'
    default:
      return '未知状态'
  }
}

// 更新服务项目状态
const updateServiceStatus = async (id: number, status: number) => {
  try {
    // 调用后端API更新状态
    await serviceService.updateServiceItemStatus(id, status)
    ElMessage.success('服务项目状态更新成功')
  } catch (error) {
    console.error('更新服务项目状态失败:', error)
    ElMessage.error('服务项目状态更新失败')
    // 恢复原状态
    loadServices()
  }
}

// 服务类别对话框相关
const showCategoryDialog = () => {
  categoryDialogTitle.value = '添加服务类别'
  resetCategoryForm()
  categoryDialogVisible.value = true
}

const showEditCategoryDialog = (row: ServiceCategory) => {
  categoryDialogTitle.value = '编辑服务类别'
  categoryForm.value = JSON.parse(JSON.stringify(row))
  categoryDialogVisible.value = true
}

const resetCategoryForm = () => {
  categoryForm.value = {
    id: undefined,
    name: '',
    description: '',
    sortOrder: 1,
    status: 1
  }
  // 确保在DOM元素存在时才调用resetFields
  if (categoryFormRef.value && categoryFormRef.value.$el && categoryFormRef.value.$el.parentNode) {
    categoryFormRef.value.resetFields()
  }
}

const submitCategoryForm = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    
    if (categoryForm.value.id) {
      // 更新服务类别
      await serviceService.updateCategory(categoryForm.value)
      ElMessage.success('更新服务类别成功')
    } else {
      // 添加服务类别
      await serviceService.addCategory(categoryForm.value)
      ElMessage.success('添加服务类别成功')
    }
    
    // 关闭对话框
    categoryDialogVisible.value = false
    
    // 重新加载数据
    loadCategories()
  } catch (error) {
    console.error('Failed to save category:', error)
    ElMessage.error('保存服务类别失败')
  }
}

const handleDeleteCategory = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该服务类别吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await serviceService.deleteCategory(id)
    ElMessage.success('删除服务类别成功')
    
    // 重新加载数据
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete category:', error)
      ElMessage.error('删除服务类别失败')
    }
  }
}

// 服务项目对话框相关
const showServiceDialog = () => {
  serviceDialogTitle.value = '添加服务项目'
  resetServiceForm()
  serviceDialogVisible.value = true
}

const showEditServiceDialog = (row: ServiceItem) => {
  serviceDialogTitle.value = '编辑服务项目'
  serviceForm.value = JSON.parse(JSON.stringify(row))
  serviceDialogVisible.value = true
}

const resetServiceForm = () => {
  serviceForm.value = {
    id: undefined,
    categoryId: categories.value.length > 0 ? (categories.value[0]?.id || 0) : 0,
    name: '',
    description: '',
    price: 0,
    duration: 30,
    staffId: undefined,
    status: 1,
    sortOrder: 1
  }
  // 确保在DOM元素存在时才调用resetFields
  if (serviceFormRef.value && serviceFormRef.value.$el && serviceFormRef.value.$el.parentNode) {
    serviceFormRef.value.resetFields()
  }
}

const submitServiceForm = async () => {
  if (!serviceFormRef.value) return
  
  try {
    await serviceFormRef.value.validate()
    
    if (serviceForm.value.id) {
      // 更新服务项目
      await serviceService.updateServiceItem(serviceForm.value)
      ElMessage.success('更新服务项目成功')
    } else {
      // 添加服务项目
      await serviceService.addServiceItem(serviceForm.value)
      ElMessage.success('添加服务项目成功')
    }
    
    // 关闭对话框
    serviceDialogVisible.value = false
    
    // 重新加载数据
    loadServices()
  } catch (error) {
    console.error('Failed to save service:', error)
    ElMessage.error('保存服务项目失败')
  }
}

const handleDeleteService = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该服务项目吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await serviceService.deleteServiceItem(id)
    ElMessage.success('删除服务项目成功')
    
    // 重新加载数据
    loadServices()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete service:', error)
      ElMessage.error('删除服务项目失败')
    }
  }
}

// 生命周期钩子
onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.service-container {
  width: 100%;
}

.card {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>