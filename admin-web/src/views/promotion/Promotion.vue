<template>
    <div class="promotion-container">
      <h2 class="title">促销活动管理</h2>
      
      <!-- 操作栏 -->
      <div class="action-bar">
        <el-button type="primary" @click="showAddDialog">
          <i class="el-icon-plus"></i> 添加促销活动
        </el-button>
        
        <el-select v-model="activeFilter" placeholder="筛选状态" style="width: 120px;">
          <el-option label="全部" value="all"></el-option>
          <el-option label="生效中" value="active"></el-option>
          <el-option label="已过期" value="expired"></el-option>
        </el-select>
      </div>
      
      <!-- 促销活动列表 -->
      <div class="card">
        <el-table
          v-loading="loading"
          :data="filteredPromotions"
          style="width: 100%"
          border
        >
          <el-table-column prop="id" label="活动ID" width="80" align="center"></el-table-column>
          <el-table-column prop="name" label="活动名称" min-width="150"></el-table-column>
          <el-table-column prop="type" label="活动类型" width="120" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.type === 1 ? 'primary' : 'success'">
                {{ scope.row.type === 1 ? '折扣' : '满减' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="活动描述" min-width="200"></el-table-column>
          <el-table-column prop="discount" label="折扣" width="100" align="center">
            <template #default="scope">
              {{ scope.row.discount ? (scope.row.discount * 10).toFixed(1) + '折' : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="minSpend" label="满减金额" width="120" align="center">
            <template #default="scope">
              {{ scope.row.minSpend ? '满¥' + scope.row.minSpend : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="discountAmount" label="减免金额" width="120" align="center">
            <template #default="scope">
              {{ scope.row.discountAmount ? '减¥' + scope.row.discountAmount : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="applyScope" label="适用范围" width="120" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.applyScope === 1 ? 'info' : 'warning'">
                {{ scope.row.applyScope === 1 ? '全部' : '指定' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="开始时间" width="180" align="center">
            <template #default="scope">
              {{ formatDateTime(scope.row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="endTime" label="结束时间" width="180" align="center">
            <template #default="scope">
              {{ formatDateTime(scope.row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="scope">
              <el-tag :type="getTagType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center">
            <template #default="scope">
              <el-button 
                type="primary" 
                size="small" 
                @click="showEditDialog(scope.row)"
                :disabled="scope.row.status === 3"
              >
                编辑
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="handleDelete(scope.row.id)"
                :disabled="scope.row.status === 2"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 添加/编辑对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="50%"
        @close="resetForm"
      >
        <el-form
          ref="promotionFormRef"
          :model="promotionForm"
          :rules="formRules"
          label-width="120px"
        >
          <el-form-item label="活动名称" prop="name">
            <el-input v-model="promotionForm.name" placeholder="请输入活动名称"></el-input>
          </el-form-item>
          
          <el-form-item label="活动类型" prop="type">
            <el-radio-group v-model="promotionForm.type">
              <el-radio :label="1">折扣</el-radio>
              <el-radio :label="2">满减</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="活动描述" prop="description">
            <el-input 
              v-model="promotionForm.description" 
              type="textarea" 
              rows="3"
              placeholder="请输入活动描述"
            ></el-input>
          </el-form-item>
          
          <!-- 折扣类型字段 -->
          <el-form-item 
            v-if="promotionForm.type === 1" 
            label="折扣值" 
            prop="discount"
          >
            <el-input-number 
              v-model="promotionForm.discount" 
              :min="0.1" 
              :max="1" 
              :step="0.1"
              :precision="1"
              placeholder="请输入折扣值(0.1-1)"
            >
              <template #append>折</template>
            </el-input-number>
          </el-form-item>
          
          <!-- 满减类型字段 -->
          <template v-if="promotionForm.type === 2">
            <el-form-item label="满多少" prop="minSpend">
              <el-input-number 
                v-model="promotionForm.minSpend" 
                :min="1" 
                :step="1"
                placeholder="请输入满减金额"
              >
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
            
            <el-form-item label="减多少" prop="discountAmount">
              <el-input-number 
                v-model="promotionForm.discountAmount" 
                :min="1" 
                :step="1"
                placeholder="请输入减免金额"
              >
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </template>
          
          <el-form-item label="适用范围" prop="applyScope">
            <el-radio-group v-model="promotionForm.applyScope">
              <el-radio :label="1">全部产品</el-radio>
              <el-radio :label="2">指定产品</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <!-- 指定产品/服务选择 -->
          <el-form-item v-if="promotionForm.applyScope === 2" label="关联产品">
            <el-select
              v-model="promotionForm.productIds"
              multiple
              filterable
              placeholder="请选择关联的产品"
              style="width: 100%"
            >
              <el-option
                v-for="product in availableProducts"
                :key="product.id"
                :label="product.name"
                :value="product.id"
              >
                <span style="float: left">{{ product.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">¥{{ product.price }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item v-if="promotionForm.applyScope === 2" label="关联服务">
            <el-select
              v-model="promotionForm.serviceIds"
              multiple
              filterable
              placeholder="请选择关联的服务"
              style="width: 100%"
            >
              <el-option
                v-for="service in availableServices"
                :key="service.id"
                :label="service.name"
                :value="service.id"
              >
                <span style="float: left">{{ service.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">¥{{ service.price }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="promotionForm.startTime"
              type="datetime"
              placeholder="请选择开始时间"
              style="width: 100%"
            ></el-date-picker>
          </el-form-item>
          
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="promotionForm.endTime"
              type="datetime"
              placeholder="请选择结束时间"
              style="width: 100%"
            ></el-date-picker>
          </el-form-item>
          
          <el-form-item label="活动状态" prop="status">
            <el-switch v-model="promotionForm.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-form-item>
        </el-form>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitForm">确定</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import promotionService from '@/services/promotion'

// 加载状态
const loading = ref(false)

// 促销活动列表
const promotions = ref<any[]>([])

// 筛选条件
const activeFilter = ref('all')

// 可用产品和服务列表
const availableProducts = ref<any[]>([])
const availableServices = ref<any[]>([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('添加促销活动')
const promotionFormRef = ref()

// 促销活动表单数据
const promotionForm = ref({
  id: undefined,
  name: '',
  type: 1,
  description: '',
  discount: 0.8,
  minSpend: undefined,
  discountAmount: undefined,
  applyScope: 1,
  startTime: '' as Date | string,
  endTime: '' as Date | string,
  status: 1,
  productIds: [] as number[],
  serviceIds: [] as number[]
})

// 表单验证规则
 // 动态表单验证规则
 const formRules = computed(() => {
   const baseRules = {
     name: [
       { required: true, message: '请输入活动名称', trigger: 'blur' },
       { min: 2, max: 50, message: '活动名称长度在 2 到 50 个字符', trigger: 'blur' }
     ],
     description: [
       { required: true, message: '请输入活动描述', trigger: 'blur' },
       { min: 5, max: 200, message: '活动描述长度在 5 到 200 个字符', trigger: 'blur' }
     ],
     startTime: [
       { required: true, message: '请选择开始时间', trigger: 'change' }
     ],
     endTime: [
       { required: true, message: '请选择结束时间', trigger: 'change' }
     ],
     status: [
       { required: true, message: '请选择活动状态', trigger: 'change' }
     ]
   }
   
   // 根据活动类型添加不同的验证规则
   if (promotionForm.value.type === 1) {
     // 折扣类型的验证规则
     baseRules.discount = [
       { required: true, message: '请输入折扣值', trigger: 'blur' },
       { type: 'number', min: 0.1, max: 1, message: '折扣值必须在 0.1 到 1 之间', trigger: 'blur' }
     ]
   } else if (promotionForm.value.type === 2) {
     // 满减类型的验证规则
     baseRules.minSpend = [
       { required: true, message: '请输入满减金额', trigger: 'blur' },
       { type: 'number', min: 1, message: '满减金额必须大于 0', trigger: 'blur' }
     ]
     baseRules.discountAmount = [
       { required: true, message: '请输入减免金额', trigger: 'blur' },
       { type: 'number', min: 1, message: '减免金额必须大于 0', trigger: 'blur' }
     ]
   }
   
   return baseRules
 })

// 根据筛选条件过滤促销活动
const filteredPromotions = computed(() => {
  if (activeFilter.value === 'all') {
    return promotions.value
  } else if (activeFilter.value === 'active') {
    return promotions.value.filter(item => item.status === 1)
  } else if (activeFilter.value === 'expired') {
    return promotions.value.filter(item => item.status === 0 || item.status === 3)
  }
  return promotions.value
})

// 加载促销活动列表
const loadPromotions = async () => {
  try {
    loading.value = true
    const data = await promotionService.getAllPromotions()
    promotions.value = data
  } catch (error) {
    ElMessage.error('加载促销活动失败')
    console.error('Failed to load promotions:', error)
  } finally {
    loading.value = false
  }
}

// 显示添加对话框
const showAddDialog = async () => {
  dialogTitle.value = '添加促销活动'
  resetForm()
  
  // 加载可用产品和服务列表
  await loadAvailableProductsAndServices()
  
  dialogVisible.value = true
}

// 加载可用产品和服务列表
const loadAvailableProductsAndServices = async () => {
  try {
    const data = await promotionService.getAvailableProductsAndServices()
    if (data) {
      availableProducts.value = data.products || []
      availableServices.value = data.services || []
    }
  } catch (error) {
    console.error('Failed to load available products and services:', error)
  }
}

// 显示编辑对话框
const showEditDialog = async (row: any) => {
  dialogTitle.value = '编辑促销活动'
  // 深拷贝对象，避免直接修改表格数据
  promotionForm.value = JSON.parse(JSON.stringify(row))
  
  // 加载可用产品和服务列表
  await loadAvailableProductsAndServices()
  
  // 如果是编辑模式，加载促销活动的关联产品和服务信息
  if (row.id) {
    try {
      const detail = await promotionService.getPromotionDetailWithAssociations(row.id)
      if (detail) {
        promotionForm.value.productIds = detail.productIds || []
        promotionForm.value.serviceIds = detail.serviceIds || []
      }
    } catch (error) {
      console.error('Failed to load promotion detail:', error)
    }
  }
  
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  promotionForm.value = {
    id: undefined,
    name: '',
    type: 1,
    description: '',
    discount: 0.8,
    minSpend: undefined,
    discountAmount: undefined,
    applyScope: 1,
    startTime: '',
    endTime: '',
    status: 1
  }
  // 确保在DOM元素存在时才调用resetFields
  if (promotionFormRef.value && promotionFormRef.value.$el && promotionFormRef.value.$el.parentNode) {
    promotionFormRef.value.resetFields()
  }
}

// 提交表单
const submitForm = async () => {
  if (!promotionFormRef.value) return
  
  try {
    await promotionFormRef.value.validate()
    
    // 格式化时间
    const formData = {
      ...promotionForm.value,
      startTime: promotionForm.value.startTime ? (typeof promotionForm.value.startTime === 'object' ? promotionForm.value.startTime.toISOString() : promotionForm.value.startTime) : '',
      endTime: promotionForm.value.endTime ? (typeof promotionForm.value.endTime === 'object' ? promotionForm.value.endTime.toISOString() : promotionForm.value.endTime) : ''
    }
    
    // 如果适用范围是"全部产品"，清空关联的产品/服务列表
    if (formData.applyScope === 1) {
      formData.productIds = []
      formData.serviceIds = []
    }
    
    if (formData.id) {
      // 更新促销活动及关联关系
      await promotionService.savePromotionWithAssociations(formData)
      ElMessage.success('更新促销活动成功')
    } else {
      // 添加促销活动及关联关系
      await promotionService.savePromotionWithAssociations(formData)
      ElMessage.success('添加促销活动成功')
    }
    
    // 关闭对话框
    dialogVisible.value = false
    
    // 重新加载数据
    loadPromotions()
  } catch (error) {
    console.error('Failed to save promotion:', error)
    ElMessage.error('保存促销活动失败')
  }
}

// 删除促销活动
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该促销活动吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await promotionService.deletePromotion(id)
    ElMessage.success('删除促销活动成功')
    
    // 重新加载数据
    loadPromotions()
  } catch (error) {
    // 如果用户取消删除，不显示错误信息
    if (error !== 'cancel') {
      console.error('Failed to delete promotion:', error)
      ElMessage.error('删除促销活动失败')
    }
  }
}

// 获取状态文本
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '未激活',
    1: '生效中',
    2: '已过期',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

// 格式化日期时间
const formatDateTime = (dateTime: string | Date) => {
  if (!dateTime) return ''
  
  const date = typeof dateTime === 'string' ? new Date(dateTime) : dateTime
  
  if (isNaN(date.getTime())) return ''
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 生命周期钩子
onMounted(() => {
  loadPromotions()
})
</script>

<style scoped>
.promotion-container {
  width: 100%;
  height: 100%;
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

/* 响应式设计 */
@media (max-width: 1200px) {
  .card {
    padding: 16px;
  }
}

@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .card {
    padding: 12px;
  }
}

@media (max-width: 480px) {
  .card {
    padding: 8px;
  }
}
</style>