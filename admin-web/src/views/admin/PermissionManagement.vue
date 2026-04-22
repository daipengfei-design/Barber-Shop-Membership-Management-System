<template>
  <div class="permission-management">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>权限管理</h2>
      <div class="action-buttons">
        <el-button type="primary" @click="handleAdd">添加权限</el-button>
        <el-button @click="handleRefresh">刷新</el-button>
      </div>
    </div>

    <!-- 权限树 -->
    <div class="permission-tree-container" v-loading="loading">
      <el-tree
        ref="permissionTreeRef"
        :data="permissionTree"
        :props="treeProps"
        node-key="permissionId"
        :expand-on-click-node="false"
        :default-expand-all="true"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <div class="node-content">
              <span class="permission-name">{{ data.permissionName }}</span>
              <span class="permission-code">{{ data.permissionCode }}</span>
              <span class="permission-type">{{ getPermissionTypeText(data.permissionType) }}</span>
              <span class="permission-status">
                <el-tag :type="data.status === 1 ? 'success' : 'danger'" size="small">
                  {{ data.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </span>
              <span class="node-actions">
                <el-button
                  size="small"
                  type="primary"
                  link
                  @click="handleEdit(data)"
                >
                  编辑
                </el-button>
                <el-button
                  size="small"
                  type="primary"
                  link
                  @click="handleAddChild(data)"
                >
                  添加子权限
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  link
                  @click="handleDelete(data)"
                >
                  删除
                </el-button>
              </span>
            </div>
          </div>
        </template>
      </el-tree>
    </div>

    <!-- 添加/编辑权限对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加权限' : '编辑权限'"
      width="600px"
    >
      <el-form
        ref="permissionFormRef"
        :model="permissionForm"
        :rules="permissionFormRules"
        label-width="100px"
      >
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="permissionForm.permissionName" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="permissionForm.permissionCode" placeholder="请输入权限编码" />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="permissionForm.permissionType" placeholder="请选择权限类型" style="width: 100%;">
            <el-option label="菜单权限" :value="1" />
            <el-option label="按钮权限" :value="2" />
            <el-option label="接口权限" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="父级权限" prop="parentId">
          <el-tree-select
            v-model="permissionForm.parentId"
            :data="permissionTree"
            :props="{ value: 'permissionId', label: 'permissionName', children: 'children' }"
            placeholder="请选择父级权限"
            style="width: 100%;"
            clearable
          />
        </el-form-item>
        <el-form-item label="菜单路径" prop="menuPath">
          <el-input v-model="permissionForm.menuPath" placeholder="请输入菜单路径" />
        </el-form-item>
        <el-form-item label="API路径" prop="apiPath">
          <el-input v-model="permissionForm.apiPath" placeholder="请输入API路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="permissionForm.icon" placeholder="请输入图标类名" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="permissionForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="permissionForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="permissionForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入描述信息" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" :loading="submitLoading">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { 
  getPermissionTree, 
  addPermission, 
  updatePermission, 
  deletePermission,
  type SysPermission
} from '@/services/role'

// 响应式数据
const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const dialogType = ref<'add' | 'edit'>('add')
const permissionFormRef = ref<FormInstance>()
const permissionTreeRef = ref()

// 当前操作的权限ID
const currentParentId = ref<number | undefined>(undefined)

// 权限树数据
const permissionTree = ref<SysPermission[]>([])

// 权限表单
const permissionForm = reactive<SysPermission>({
  permissionName: '',
  permissionCode: '',
  permissionType: 1,
  parentId: undefined,
  menuPath: '',
  apiPath: '',
  icon: '',
  sort: 0,
  status: 1,
  description: ''
})

// 树形配置
const treeProps = {
  children: 'children',
  label: 'permissionName'
}

// 表单验证规则
const permissionFormRules: FormRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 50, message: '权限名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限编码', trigger: 'blur' },
    { min: 2, max: 50, message: '权限编码长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  permissionType: [
    { required: true, message: '请选择权限类型', trigger: 'change' }
  ],
  menuPath: [
    { required: false, message: '请输入菜单路径', trigger: 'blur' }
  ],
  apiPath: [
    { required: false, message: '请输入API路径', trigger: 'blur' }
  ],
  sort: [
    { required: true, message: '请输入排序值', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 权限类型文本映射
const getPermissionTypeText = (permissionType: number) => {
  const map = {
    1: '菜单',
    2: '按钮',
    3: '接口'
  }
  return map[permissionType as keyof typeof map] || '未知'
}

// 获取权限树
const fetchPermissionTree = async () => {
  loading.value = true
  try {
    const response = await getPermissionTree()
    // API响应拦截器已经处理了数据结构，直接使用response作为权限树数据
    permissionTree.value = Array.isArray(response) ? response : []
    console.log('权限树数据:', permissionTree.value)
  } catch (error) {
    console.error('获取权限树失败:', error)
    ElMessage.error('获取权限树失败')
  } finally {
    loading.value = false
  }
}

// 刷新
const handleRefresh = () => {
  fetchPermissionTree()
}

// 添加权限
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  
  // 重置表单
  Object.assign(permissionForm, {
    permissionId: undefined,
    permissionName: '',
    permissionCode: '',
    permissionType: 1,
    parentId: currentParentId.value,
    menuPath: '',
    apiPath: '',
    icon: '',
    sort: 0,
    status: 1,
    description: ''
  })
}

// 添加子权限
const handleAddChild = (data: SysPermission) => {
  currentParentId.value = data.permissionId
  handleAdd()
}

// 编辑权限
const handleEdit = (data: SysPermission) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  
  // 填充表单数据
  Object.assign(permissionForm, data)
}

// 删除权限
const handleDelete = async (data: SysPermission) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除权限 "${data.permissionName}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    await deletePermission(data.permissionId!)
    ElMessage.success('删除成功')
    await fetchPermissionTree()
  } catch (error) {
    console.error('删除权限失败:', error)
    if (!error.canceled) {
      ElMessage.error('删除失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

// 提交权限表单
const handleSubmit = async () => {
  if (!permissionFormRef.value) return
  
  submitLoading.value = true
  try {
    await permissionFormRef.value.validate()
    
    if (dialogType.value === 'add') {
      await addPermission(permissionForm)
      ElMessage.success('添加成功')
    } else {
      await updatePermission(permissionForm)
      ElMessage.success('更新成功')
    }
    
    dialogVisible.value = false
    await fetchPermissionTree()
  } catch (error) {
    console.error('提交权限表单失败:', error)
    if (!error.canceled) {
      ElMessage.error('操作失败，请重试')
    }
  } finally {
    submitLoading.value = false
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchPermissionTree()
})
</script>

<style scoped>
.permission-management {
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

.permission-tree-container {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 20px;
  background-color: #fff;
}

.tree-node {
  width: 100%;
}

.node-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 4px 0;
}

.permission-name {
  font-weight: 600;
  min-width: 120px;
}

.permission-code {
  color: #666;
  font-size: 12px;
  min-width: 120px;
}

.permission-type {
  color: #409eff;
  font-size: 12px;
  min-width: 40px;
}

.permission-status {
  min-width: 60px;
}

.node-actions {
  min-width: 150px;
  text-align: right;
}

.node-actions .el-button {
  margin-left: 8px;
}
</style>