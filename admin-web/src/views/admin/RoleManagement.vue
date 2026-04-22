<template>
  <div class="role-management">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>角色管理</h2>
      <el-button type="primary" @click="handleAdd">添加角色</el-button>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable />
        </el-form-item>
        <el-form-item label="角色标识">
          <el-input v-model="searchForm.roleKey" placeholder="请输入角色标识" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 角色列表 -->
    <el-table
      v-loading="loading"
      :data="roleList"
      border
      style="width: 100%"
    >
      <el-table-column prop="id" label="角色ID" width="100" />
      <el-table-column prop="roleName" label="角色名称" width="150" />
      <el-table-column prop="roleKey" label="角色标识" width="150" />
      <el-table-column prop="sort" label="排序" width="100" />
      <el-table-column prop="dataScope" label="数据范围" width="120">
        <template #default="scope">
          {{ getDataScopeText(scope.row.dataScope) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.updateTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="scope">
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
            type="primary"
            link
            @click="handlePermission(scope.row)"
          >
            权限分配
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

    <!-- 添加/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加角色' : '编辑角色'"
      width="600px"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleFormRules"
        label-width="100px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="roleForm.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="roleForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-select v-model="roleForm.dataScope" placeholder="请选择数据范围" style="width: 100%;">
            <el-option label="全部数据" :value="0" />
            <el-option label="本部门数据" :value="1" />
            <el-option label="本部门及以下数据" :value="2" />
            <el-option label="仅本人数据" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="roleForm.remark" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入备注信息" 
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

    <!-- 权限分配对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="权限分配"
      width="800px"
      @close="handlePermissionDialogClose"
    >
      <div class="permission-tree" v-loading="permissionTreeLoading">
        <template v-if="permissionTree.length > 0">
          <el-tree
            ref="permissionTreeRef"
            :data="permissionTree"
            show-checkbox
            node-key="permissionId"
            :props="{
              children: 'children',
              label: 'permissionName'
            }"
            :check-strictly="false"
            @check-change="handleCheckChange"
          />
        </template>
        <template v-else-if="!permissionTreeLoading">
          <div style="text-align: center; padding: 40px; color: #909399;">
            暂无权限数据
          </div>
        </template>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handlePermissionCancel" :loading="permissionSubmitLoading">取消</el-button>
          <el-button type="primary" @click="handlePermissionSubmit" :loading="permissionSubmitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { 
  getRoleList, 
  addRole, 
  updateRole, 
  deleteRole,
  getRoleById,
  getRolePermissionIds,
  assignPermissions,
  getPermissionTree,
  type AdminRole,
  type SysPermission
} from '@/services/role'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const permissionSubmitLoading = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const roleFormRef = ref<FormInstance>()
const permissionTreeRef = ref()

// 当前操作的角色ID
const currentRoleId = ref<number>(0)

// 搜索表单
const searchForm = reactive({
  roleName: '',
  roleKey: '',
  status: undefined as number | undefined
})

// 角色表单
const roleForm = reactive<AdminRole>({
  roleName: '',
  roleKey: '',
  sort: 0,
  dataScope: 0,
  status: 1,
  remark: ''
})

// 权限树数据
const permissionTree = ref<SysPermission[]>([])
// 权限树加载状态
const permissionTreeLoading = ref(false)
// 已选中的权限ID列表
const checkedPermissionIds = ref<number[]>([])
// 权限树是否已加载
const permissionTreeLoaded = ref(false)

// 角色列表
const roleList = ref<AdminRole[]>([])

// 分页配置
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表单验证规则
const roleFormRules: FormRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '角色名称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  roleKey: [
    { required: true, message: '请输入角色标识', trigger: 'blur' },
    { min: 2, max: 20, message: '角色标识长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  sort: [
    { required: true, message: '请输入排序值', trigger: 'blur' }
  ],
  dataScope: [
    { required: true, message: '请选择数据范围', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 数据范围文本映射
const getDataScopeText = (dataScope: number) => {
  const map = {
    0: '全部数据',
    1: '本部门数据',
    2: '本部门及以下数据',
    3: '仅本人数据'
  }
  return map[dataScope as keyof typeof map] || '未知'
}

// 格式化日期
const formatDate = (date: string | Date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

// 获取角色列表
const fetchRoleList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const response = await getRoleList(params)
    roleList.value = response.data || []
    pagination.total = response.total || 0
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

// 获取权限树
const fetchPermissionTree = async () => {
  if (permissionTreeLoaded.value) return // 如果已加载则不再重复加载
  
  permissionTreeLoading.value = true
  try {
    const response = await getPermissionTree()
    console.log('权限树响应:', response)
    // 根据响应拦截器返回的格式处理数据
    permissionTree.value = response.data || response || []
    permissionTreeLoaded.value = true // 标记已加载
  } catch (error) {
    console.error('获取权限树失败:', error)
    ElMessage.error('获取权限树失败')
  } finally {
    permissionTreeLoading.value = false
  }
}

// 处理权限选择变化
const handleCheckChange = (data: any, checked: boolean) => {
  console.log('权限选择变化:', { data, checked })
  
  // 获取当前所有选中的权限ID（包括半选中的父节点）
  const allCheckedKeys = permissionTreeRef.value.getCheckedKeys()
  const halfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()
  
  // 合并完全选中和半选中的权限ID
  const allSelectedKeys = [...allCheckedKeys, ...halfCheckedKeys]
  
  // 更新选中的权限ID列表
  checkedPermissionIds.value = allSelectedKeys
  
  console.log('当前选中的权限ID:', checkedPermissionIds.value)
  console.log('完全选中的权限ID:', allCheckedKeys)
  console.log('半选中的权限ID:', halfCheckedKeys)
}

// 获取角色权限ID列表
const fetchRolePermissionIds = async (roleId: number) => {
  try {
    const response = await getRolePermissionIds(roleId)
    console.log('获取角色权限ID列表，角色ID:', roleId, '完整响应:', response)
    
    // API响应拦截器已处理数据结构，直接使用response作为权限ID数组
    const permissionIds = Array.isArray(response) ? response : []
    console.log('解析后的权限ID列表:', permissionIds)
    
    // 清空后再赋值，确保响应式更新
    checkedPermissionIds.value = []
    // 在下一个渲染周期赋值，确保树组件能正确响应
    await nextTick()
    checkedPermissionIds.value = permissionIds
    console.log('已设置checkedPermissionIds:', checkedPermissionIds.value)
    
    // 等待权限树组件完全渲染和初始化
    await nextTick()
    
    // 确保权限树组件存在且数据已加载
    if (permissionTreeRef.value && permissionTree.value.length > 0) {
      console.log('开始设置权限树选中状态，权限树数据长度:', permissionTree.value.length)
      
      // 添加延迟确保权限树组件完全初始化
      await new Promise(resolve => setTimeout(resolve, 100))
      
      // 设置权限树选中状态
      permissionTreeRef.value.setCheckedKeys(checkedPermissionIds.value)
      
      // 验证选中状态是否设置成功
      await nextTick()
      const actualCheckedKeys = permissionTreeRef.value.getCheckedKeys()
      console.log('权限树选中状态设置完成，实际选中权限ID:', actualCheckedKeys)
      
      // 如果设置失败，记录警告信息
      if (actualCheckedKeys.length !== checkedPermissionIds.value.length) {
        console.warn('权限树选中状态设置异常，期望:', checkedPermissionIds.value.length, '实际:', actualCheckedKeys.length)
      }
    } else {
      console.warn('权限树组件引用不存在或权限树数据未加载')
    }
  } catch (error) {
    console.error('获取角色权限失败:', error)
    ElMessage.error('获取角色权限失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchRoleList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    roleName: '',
    roleKey: '',
    status: undefined
  })
  pagination.page = 1
  fetchRoleList()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  fetchRoleList()
}

// 当前页改变
const handleCurrentChange = (page: number) => {
  pagination.page = page
  fetchRoleList()
}

// 添加角色
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  
  // 重置表单
  Object.assign(roleForm, {
    id: undefined,
    roleName: '',
    roleKey: '',
    sort: 0,
    dataScope: 0,
    status: 1,
    remark: ''
  })
}

// 编辑角色
const handleEdit = async (row: AdminRole) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  
  try {
    // 通过API获取完整的角色数据，确保数据一致性
    const response = await getRoleById(row.id!)
    // 填充表单数据
    Object.assign(roleForm, response.data)
  } catch (error) {
    console.error('获取角色详情失败:', error)
    ElMessage.error('获取角色详情失败')
    // 如果API调用失败，回退到使用行数据
    Object.assign(roleForm, row)
  }
}

// 权限分配
const handlePermission = async (row: AdminRole) => {
  currentRoleId.value = row.id!
  permissionDialogVisible.value = true
  
  console.log('打开权限分配对话框，角色ID:', row.id)
  
  // 显示权限树加载状态
  permissionTreeLoading.value = true
  try {
    // 确保权限树已加载
    if (!permissionTreeLoaded.value) {
      console.log('权限树未加载，开始加载权限树')
      await fetchPermissionTree()
    }
    
    // 等待权限树组件完全渲染和数据加载
    await nextTick()
    
    // 确保权限树数据已加载完成
    if (permissionTree.value.length === 0) {
      console.warn('权限树数据为空，重新加载权限树')
      await fetchPermissionTree()
    }
    
    // 等待权限树组件完全初始化
    await new Promise(resolve => setTimeout(resolve, 200))
    
    // 获取角色权限ID并设置选中状态
    await fetchRolePermissionIds(row.id!)
    
    // 额外等待确保权限树组件已完全初始化
    await nextTick()
    
    // 最终验证权限树选中状态
    if (permissionTreeRef.value) {
      const finalCheckedKeys = permissionTreeRef.value.getCheckedKeys()
      console.log('权限分配对话框初始化完成，最终选中权限ID:', finalCheckedKeys)
    }
    
    console.log('权限分配对话框初始化完成')
  } catch (error) {
    console.error('权限分配对话框初始化失败:', error)
    ElMessage.error('权限分配对话框初始化失败')
  } finally {
    permissionTreeLoading.value = false
  }
}

// 处理权限对话框关闭事件
const handlePermissionDialogClose = () => {
  // 清空权限选择状态
  checkedPermissionIds.value = []
  if (permissionTreeRef.value) {
    permissionTreeRef.value.setCheckedKeys([])
  }
}

// 处理权限取消按钮点击
const handlePermissionCancel = () => {
  permissionDialogVisible.value = false
}

// 删除角色
const handleDelete = async (row: AdminRole) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色 "${row.roleName}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteRole(row.id!)
    ElMessage.success('删除成功')
    fetchRoleList()
  } catch (error) {
    console.error('删除角色失败:', error)
  }
}

// 提交角色表单
const handleSubmit = async () => {
  if (!roleFormRef.value) return
  
  try {
    await roleFormRef.value.validate()
    
    if (dialogType.value === 'add') {
      await addRole(roleForm)
      ElMessage.success('添加成功')
    } else {
      await updateRole(roleForm)
      ElMessage.success('更新成功')
    }
    
    dialogVisible.value = false
    fetchRoleList()
  } catch (error) {
    console.error('提交角色表单失败:', error)
  }
}

// 提交权限分配
const handlePermissionSubmit = async () => {
  if (!permissionTreeRef.value) {
    ElMessage.warning('权限树组件未初始化，请稍后重试')
    return
  }
  
  permissionSubmitLoading.value = true
  try {
    // 参数验证
    if (!currentRoleId.value || currentRoleId.value <= 0) {
      ElMessage.warning('请选择有效的角色')
      return
    }
    
    // 添加延迟确保权限树组件状态完全同步
    await nextTick()
    
    // 获取权限树组件的选中状态
    const allCheckedKeys = permissionTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()
    
    // 合并完全选中和半选中的权限ID
    let checkedKeys = [...allCheckedKeys, ...halfCheckedKeys]
    
    console.log('权限树选中状态:', {
      allCheckedKeys,
      halfCheckedKeys,
      checkedKeys,
      checkedPermissionIds: checkedPermissionIds.value
    })
    
    // 如果权限树的选中状态为空，但checkedPermissionIds不为空，则使用checkedPermissionIds
    if (checkedKeys.length === 0 && checkedPermissionIds.value.length > 0) {
      console.log('权限树选中状态为空，使用checkedPermissionIds:', checkedPermissionIds.value)
      checkedKeys = [...checkedPermissionIds.value]
      
      // 同步权限树的选中状态
      permissionTreeRef.value.setCheckedKeys(checkedKeys)
      
      // 再次获取权限树的选中状态
      await nextTick()
      const newAllCheckedKeys = permissionTreeRef.value.getCheckedKeys()
      const newHalfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()
      checkedKeys = [...newAllCheckedKeys, ...newHalfCheckedKeys]
      console.log('同步后权限树选中状态:', checkedKeys)
    }
    
    // 过滤掉undefined、null等无效值，确保只提交有效的权限ID
    let permissionIds = checkedKeys.filter(id => id !== undefined && id !== null && id !== '' && !isNaN(id) && Number(id) > 0)
    
    console.log('最终处理的权限ID列表:', permissionIds)
    
    // 空权限列表确认 - 只有当确实没有选择任何权限时才提示
    if (permissionIds.length === 0) {
      // 确认是否清空权限
      const confirmResult = await ElMessageBox.confirm(
        '当前未选择任何权限，确定要清空该角色的所有权限吗？',
        '确认提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).catch(() => false)
      
      if (confirmResult !== 'confirm') {
        return // 用户取消操作
      }
    }
    
    await assignPermissions(currentRoleId.value, permissionIds)
    
    // 刷新角色列表，确保获取最新数据
    await fetchRoleList()
    
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
    
    // 关闭对话框后清空权限选择状态
    await nextTick()
    checkedPermissionIds.value = []
    if (permissionTreeRef.value) {
      permissionTreeRef.value.setCheckedKeys([])
    }
  } catch (error) {
    console.error('权限分配失败:', error)
    // 更友好的错误提示
    if (error.response?.data?.message) {
      ElMessage.error('权限分配失败: ' + error.response.data.message)
    } else {
      ElMessage.error('权限分配失败')
    }
  } finally {
    permissionSubmitLoading.value = false
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchRoleList()
  // 预加载权限树，避免打开模态框时的加载延迟
  fetchPermissionTree()
})
</script>

<style scoped>
.role-management {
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
  font-weight: 600;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.search-form {
  margin-bottom: 0;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.permission-tree {
  max-height: 400px;
  overflow-y: auto;
}
</style>