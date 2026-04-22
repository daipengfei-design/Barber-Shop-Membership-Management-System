<template>
  <div class="inventory-container">
    <div class="page-header">
      <h1>库存管理</h1>
      <p>管理产品分类和产品信息</p>
    </div>

    <div class="content-tabs">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 产品分类标签页 -->
        <el-tab-pane label="产品分类" name="categories">
          <div class="tab-content">
            <!-- 分类操作按钮 -->
            <div class="action-bar">
              <el-button type="primary" @click="handleAddCategory">
                <el-icon><Plus /></el-icon> 新增分类
              </el-button>
            </div>

            <!-- 分类列表 -->
            <el-card shadow="hover" class="table-card">
              <el-table
                v-loading="categoryLoading"
                :data="categories"
                style="width: 100%"
                border
                @sort-change="handleCategorySort"
              >
                <el-table-column prop="name" label="分类名称" />
                <el-table-column prop="description" label="描述" show-overflow-tooltip />
                <el-table-column prop="sortOrder" label="排序" width="100" sortable />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                      {{ scope.row.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="handleEditCategory(scope.row)">
                      <el-icon><Edit /></el-icon> 编辑
                    </el-button>
                    <el-button size="small" type="danger" @click="handleDeleteCategory(scope.row)">
                      <el-icon><Delete /></el-icon> 删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 产品标签页 -->
        <el-tab-pane label="产品管理" name="products">
          <div class="tab-content">
            <!-- 产品筛选和操作 -->
            <div class="action-bar">
              <div class="filter-group">
                <el-select v-model="productFilter.categoryId" placeholder="产品分类" style="width: 150px; margin-right: 10px;">
                  <el-option label="全部" value="" />
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
                <el-input
                  v-model="productFilter.keyword"
                  placeholder="产品名称或条码"
                  style="width: 250px; margin-right: 10px;"
                  clearable
                >
                  <template #append>
                    <el-button @click="fetchProducts"><el-icon><Search /></el-icon></el-button>
                  </template>
                </el-input>
              </div>
              <el-button type="primary" @click="handleAddProduct">
                <el-icon><Plus /></el-icon> 新增产品
              </el-button>
            </div>

            <!-- 产品列表 -->
            <el-card shadow="hover" class="table-card">
              <el-table
                v-loading="productLoading"
                :data="products"
                style="width: 100%"
                border
                @sort-change="handleProductSort"
              >
                <el-table-column prop="name" label="产品名称" />
                <el-table-column prop="categoryId" label="分类" width="120">
                  <template #default="scope">
                    <span :title="scope.row.categoryName">{{ scope.row.categoryName || getCategoryName(scope.row.categoryId) }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="price" label="售价" width="100">
                  <template #default="scope">
                    {{ scope.row.price.toFixed(2) }}
                  </template>
                </el-table-column>
                <el-table-column prop="costPrice" label="成本" width="100">
                  <template #default="scope">
                    {{ (scope.row.costPrice || 0).toFixed(2) }}
                  </template>
                </el-table-column>
                <el-table-column prop="stock" label="库存" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.stock <= scope.row.minStock ? 'danger' : 'success'">
                      {{ scope.row.stock }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="minStock" label="最低库存" width="100" />
                <el-table-column prop="unit" label="单位" width="80" />
                <el-table-column prop="barcode" label="条码" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                      {{ scope.row.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="handleEditProduct(scope.row)">
                      <el-icon><Edit /></el-icon> 编辑
                    </el-button>
                    <el-button size="small" type="danger" @click="handleDeleteProduct(scope.row)">
                      <el-icon><Delete /></el-icon> 删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="productPagination.page"
                  v-model:page-size="productPagination.pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="productPagination.total"
                  @size-change="handleProductSizeChange"
                  @current-change="handleProductCurrentChange"
                />
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 产品分类对话框 -->
    <el-dialog
      v-model="categoryDialogVisible"
      :title="categoryDialogTitle"
      width="500px"
      @close="resetCategoryForm"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryFormRules"
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类" prop="parentId">
          <el-select v-model="categoryForm.parentId" placeholder="请选择上级分类" clearable>
            <el-option label="无" :value="0" />
            <el-option 
              v-for="category in filteredCategories" 
              :key="category.id" 
              :label="category.name" 
              :value="category.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" :step="1" />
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

    <!-- 产品对话框 -->
    <el-dialog
      v-model="productDialogVisible"
      :title="productDialogTitle"
      width="800px"
      @close="resetProductForm"
    >
      <el-form
        ref="productFormRef"
        :model="productForm"
        :rules="productFormRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品名称" prop="name">
              <el-input v-model="productForm.name" placeholder="请输入产品名称" />
            </el-form-item>
            <el-form-item label="产品分类" prop="categoryId">
              <el-select v-model="productForm.categoryId" placeholder="请选择产品分类">
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="售价" prop="price">
              <el-input-number
                v-model="productForm.price"
                :min="0"
                :step="0.01"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="成本" prop="cost">
              <el-input-number
                v-model="productForm.cost"
                :min="0"
                :step="0.01"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="productForm.stock"
                :min="0"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低库存" prop="minStock">
              <el-input-number
                v-model="productForm.minStock"
                :min="0"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="单位" prop="unit">
              <el-input v-model="productForm.unit" placeholder="请输入产品单位" />
            </el-form-item>
            <el-form-item label="条码" prop="barcode">
              <el-input v-model="productForm.barcode" placeholder="请输入产品条码" />
            </el-form-item>
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="productForm.sortOrder"
                :min="0"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-switch v-model="productForm.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="productForm.description"
            placeholder="请输入产品描述"
            type="textarea"
            rows="4"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="productDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitProductForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import productService, { Product, ProductCategory } from '@/services/product'

// 路由实例


// 认证状态


// 激活的标签页
const activeTab = ref('categories')

// 产品分类数据
const categories = ref<ProductCategory[]>([])
const categoryLoading = ref(false)

// 产品数据
const products = ref<Product[]>([])
const productLoading = ref(false)

// 产品筛选条件
const productFilter = ref({
  keyword: '',
  categoryId: '',
  sortBy: '',
  sortDesc: false
})

// 产品分页
const productPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

// 产品分类表单
const categoryFormRef = ref()
const categoryForm = ref<ProductCategory>({
  name: '',
  parentId: 0,
  sortOrder: 0,
  status: 1
})
const categoryFormRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '分类名称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  sortOrder: [
    { type: 'number', required: true, message: '请输入排序', trigger: 'blur' }
  ],
  parentId: [
    { type: 'number', required: false, trigger: 'change' }
  ]
}

// 产品分类对话框
const categoryDialogVisible = ref(false)
const categoryDialogTitle = ref('新增分类')
const categoryFormType = ref<'add' | 'edit'>('add')
const editingCategoryId = ref<number | null>(null)

// 过滤后的分类列表（编辑时排除当前分类）
const filteredCategories = computed(() => {
  if (categoryFormType.value === 'edit' && editingCategoryId.value) {
    return categories.value.filter(category => category.id !== editingCategoryId.value)
  }
  return categories.value
})

// 产品表单
const productFormRef = ref()
const productForm = ref<Product>({
  name: '',
  categoryId: 0,
  description: '',
  price: 0,
  cost: 0,
  stock: 0,
  minStock: 0,
  unit: '',
  barcode: '',
  status: 1,
  sortOrder: 0
})
const productFormRules = {
  name: [
    { required: true, message: '请输入产品名称', trigger: 'blur' },
    { min: 2, max: 50, message: '产品名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { type: 'number', required: true, message: '请选择产品分类', trigger: 'change' }
  ],
  price: [
    { type: 'number', required: true, message: '请输入售价', trigger: 'blur' }
  ],
  cost: [
    { type: 'number', required: true, message: '请输入成本', trigger: 'blur' }
  ],
  stock: [
    { type: 'number', required: true, message: '请输入库存', trigger: 'blur' }
  ],
  minStock: [
    { type: 'number', required: true, message: '请输入最低库存', trigger: 'blur' }
  ],
  unit: [
    { min: 0, max: 20, message: '单位长度不能超过 20 个字符', trigger: 'blur' }
  ]
}

// 产品对话框
const productDialogVisible = ref(false)
const productDialogTitle = ref('新增产品')
const productFormType = ref<'add' | 'edit'>('add')
const editingProductId = ref<number | null>(null)

// 获取产品分类列表
const fetchCategories = async () => {
  try {
    categoryLoading.value = true
    categories.value = await productService.getCategories()
  } catch (error) {
    ElMessage.error('获取产品分类失败')
    console.error('获取产品分类失败:', error)
  } finally {
    categoryLoading.value = false
  }
}

// 获取产品列表
const fetchProducts = async () => {
  try {
    productLoading.value = true
    const params = {
      page: productPagination.value.page,
      pageSize: productPagination.value.pageSize,
      keyword: productFilter.value.keyword,
      categoryId: productFilter.value.categoryId,
      sortBy: productFilter.value.sortBy,
      sortDesc: productFilter.value.sortDesc
    }
    const response = await productService.getProducts(params)
    console.log('fetchProducts response:', response) // 添加调试日志
    products.value = response.list
    productPagination.value.total = response.total
    console.log('products.value after fetch:', products.value) // 添加调试日志
    
    // 预加载分类名称
    for (const product of products.value) {
      const category = categories.value.find(cat => cat.id === product.categoryId)
      if (category) {
        product.categoryName = category.name
      } else {
        // 如果在现有分类中找不到，尝试从后端获取（可能是已删除的分类）
        try {
          const categoryResponse = await productService.getCategoryById(product.categoryId)
          if (categoryResponse && categoryResponse.name) {
            product.categoryName = categoryResponse.name + ' (已删除)'
          } else {
            product.categoryName = '未知'
          }
        } catch (error) {
          console.error('获取分类信息失败:', error)
          product.categoryName = '未知'
        }
      }
    }
  } catch (error) {
    ElMessage.error('获取产品列表失败')
    console.error('获取产品列表失败:', error)
  } finally {
    productLoading.value = false
  }
}

// 根据产品分类ID获取分类名称
const getCategoryName = (categoryId: number) => {
  // 在产品列表中查找已预加载的分类名称
  const product = products.value.find(p => p.categoryId === categoryId)
  if (product && product.categoryName) {
    return product.categoryName
  }
  
  // 如果在产品列表中找不到，尝试在现有分类列表中查找
  const category = categories.value.find(cat => cat.id === categoryId)
  if (category) {
    return category.name
  }
  
  return '未知'
}

// 处理产品分类排序
const handleCategorySort = () => {
  // 分类排序逻辑
}

// 处理产品排序
const handleProductSort = (sort: any) => {
  productFilter.value.sortBy = sort.prop
  productFilter.value.sortDesc = sort.order === 'descending'
  fetchProducts()
}

// 处理产品分页大小变化
const handleProductSizeChange = (size: number) => {
  productPagination.value.pageSize = size
  productPagination.value.page = 1
  fetchProducts()
}

// 处理产品分页当前页变化
const handleProductCurrentChange = (page: number) => {
  productPagination.value.page = page
  fetchProducts()
}

// 新增产品分类
const handleAddCategory = () => {
  categoryFormType.value = 'add'
  categoryDialogTitle.value = '新增分类'
  resetCategoryForm()
  categoryDialogVisible.value = true
}

// 编辑产品分类
const handleEditCategory = (row: ProductCategory) => {
  categoryFormType.value = 'edit'
  categoryDialogTitle.value = '编辑分类'
  categoryForm.value = { ...row }
  editingCategoryId.value = row.id || null
  categoryDialogVisible.value = true
}

// 删除产品分类
const handleDeleteCategory = async (row: ProductCategory) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await productService.deleteCategory(row.id!)
    ElMessage.success('删除分类成功')
    fetchCategories()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除分类失败')
      console.error('删除分类失败:', error)
    }
  }
}

// 重置产品分类表单
const resetCategoryForm = () => {
  categoryForm.value = {
    name: '',
    parentId: 0,
    sortOrder: 0,
    status: 1
  }
  editingCategoryId.value = null
  // 确保在DOM元素存在时才调用resetFields
  if (categoryFormRef.value && categoryFormRef.value.$el && categoryFormRef.value.$el.parentNode) {
    categoryFormRef.value.resetFields()
  }
}

// 提交产品分类表单
const submitCategoryForm = async () => {
  if (!categoryFormRef.value) return

  try {
    await categoryFormRef.value.validate()

    if (categoryFormType.value === 'add') {
      await productService.addCategory(categoryForm.value)
      ElMessage.success('新增分类成功')
    } else {
      await productService.updateCategory(categoryForm.value)
      ElMessage.success('更新分类成功')
    }

    categoryDialogVisible.value = false
    fetchCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交分类表单失败:', error)
    }
  }
}

// 新增产品
const handleAddProduct = () => {
  productFormType.value = 'add'
  productDialogTitle.value = '新增产品'
  resetProductForm()
  productDialogVisible.value = true
}

// 编辑产品
const handleEditProduct = (row: Product) => {
  productFormType.value = 'edit'
  productDialogTitle.value = '编辑产品'
  // 将后端的costPrice字段映射到前端的cost字段
  const productData = { ...row }
  if (productData.costPrice !== undefined) {
    productData.cost = productData.costPrice
  }
  // 确保unit字段不为null或undefined，并设置默认值
  if (!productData.unit) {
    productData.unit = '个'
  }
  console.log('编辑产品数据:', productData) // 添加调试日志
  productForm.value = productData
  editingProductId.value = row.id || null
  productDialogVisible.value = true
}

// 删除产品
const handleDeleteProduct = async (row: Product) => {
  try {
    await ElMessageBox.confirm('确定要删除该产品吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await productService.deleteProduct(row.id!)
    ElMessage.success('删除产品成功')
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除产品失败')
      console.error('删除产品失败:', error)
    }
  }
}

// 重置产品表单
const resetProductForm = () => {
  productForm.value = {
    name: '',
    categoryId: 0,
    description: '',
    price: 0,
    cost: 0,
    stock: 0,
    minStock: 0,
    unit: '',
    barcode: '',
    status: 1,
    sortOrder: 0
  }
  editingProductId.value = null
  // 确保在DOM元素存在时才调用resetFields
  if (productFormRef.value && productFormRef.value.$el && productFormRef.value.$el.parentNode) {
    productFormRef.value.resetFields()
  }
}

// 提交产品表单
const submitProductForm = async () => {
  if (!productFormRef.value) return

  try {
    // 手动验证表单
    const isValid = await productFormRef.value.validate().catch((error: any) => {
      console.error('表单验证失败:', error)
      throw error
    })
    
    console.log('表单验证通过，提交数据:', productForm.value) // 添加调试日志

    if (productFormType.value === 'add') {
      await productService.addProduct(productForm.value)
      ElMessage.success('新增产品成功')
    } else {
      await productService.updateProduct(productForm.value)
      ElMessage.success('更新产品成功')
    }

    productDialogVisible.value = false
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交产品表单失败:', error)
      
      // 处理表单验证错误
      if (error && typeof error === 'object' && error !== null) {
        // 如果是Element Plus的表单验证错误
        if (Object.keys(error).length > 0) {
          const errorMessages = []
          for (const [field, messages] of Object.entries(error)) {
            if (Array.isArray(messages)) {
              errorMessages.push(`${field}: ${messages.join(', ')}`)
            } else {
              errorMessages.push(`${field}: ${messages}`)
            }
          }
          ElMessage.error(`表单验证失败:\n${errorMessages.join('\n')}`)
        } else {
          ElMessage.error('表单验证失败，请检查输入内容')
        }
      } else {
        ElMessage.error('提交产品表单失败: ' + (error?.message || error))
      }
    }
  }
}

// 监听产品筛选条件变化
watch(
  () => productFilter.value,
  () => {
    productPagination.value.page = 1 // 重置到第一页
    fetchProducts()
  },
  { deep: true }
)

// 页面加载时获取数据
onMounted(() => {
  console.log('Inventory component mounted') // 添加调试日志
  fetchCategories()
  fetchProducts()
})
</script>

<style scoped>
.inventory-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 24px;
  margin-bottom: 8px;
  color: #333;
}

.page-header p {
  font-size: 14px;
  color: #666;
}

.content-tabs {
  margin-top: 20px;
}

.tab-content {
  padding: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-group {
  display: flex;
  align-items: center;
}

.table-card {
  margin-top: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .inventory-container {
    padding: 10px;
  }

  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group {
    margin-bottom: 10px;
  }

  .filter-group .el-select,
  .filter-group .el-input {
    margin-right: 0;
    margin-bottom: 10px;
    width: 100%;
  }
}
</style>