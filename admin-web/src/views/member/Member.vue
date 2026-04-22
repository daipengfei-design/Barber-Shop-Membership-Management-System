<template>
    <div class="member-container">
      <h2 class="title">会员管理</h2>
      
      <!-- 操作栏 -->
      <div class="action-bar">
        <el-button type="primary" @click="showAddDialog">
          <i class="el-icon-plus"></i> 添加会员
        </el-button>
        
        <div class="search-area">
          <el-input
            v-model="searchForm.memberNumber"
            placeholder="会员卡号"
            clearable
            style="width: 150px; margin-right: 10px"
          ></el-input>
          
          <el-input
            v-model="searchForm.name"
            placeholder="会员姓名"
            clearable
            style="width: 150px; margin-right: 10px"
          ></el-input>
          
          <el-input
            v-model="searchForm.phone"
            placeholder="手机号码"
            clearable
            style="width: 150px; margin-right: 10px"
          ></el-input>
          
          <el-select
            v-model="searchForm.cardLevel"
            placeholder="会员等级"
            style="width: 120px; margin-right: 10px"
          >
            <el-option label="全部" value=""></el-option>
            <el-option
              v-for="level in memberLevels"
              :key="level.id"
              :label="level.name"
              :value="level.id"
            ></el-option>
          </el-select>
          
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
      </div>
      
      <!-- 会员列表 -->
      <div class="card">
        <el-table
          v-loading="loading"
          :data="members"
          style="width: 100%"
          border
          :fit="true"
        >
          <el-table-column prop="memberNumber" label="会员卡号" min-width="120" align="center"></el-table-column>
          <el-table-column prop="name" label="姓名" min-width="80"></el-table-column>
          <el-table-column prop="gender" label="性别" width="60" align="center">
            <template #default="scope">
              <span>{{ scope.row.gender === 1 ? '男' : '女' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号码" min-width="120"></el-table-column>
          <el-table-column prop="cardLevel" label="会员等级" min-width="100" align="center">
            <template #default="scope">
              <el-tag :type="getLevelTagType(scope.row.cardLevel)">
                {{ getLevelName(scope.row.cardLevel) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalPoints" label="积分" min-width="80" align="center"></el-table-column>
          <el-table-column prop="balance" label="余额" min-width="100" align="center">
            <template #default="scope">
              <span>¥{{ scope.row.balance.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalConsume" label="累计消费" min-width="100" align="center">
            <template #default="scope">
              <span>¥{{ scope.row.totalConsume.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" min-width="80" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '正常' : '冻结' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="showEditDialog(scope.row)">
                编辑
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="handleDelete(scope.row.id)"
                :disabled="scope.row.status === 0"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pagination.currentPage"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="pagination.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
          ></el-pagination>
        </div>
      </div>
      


      <!-- 添加/编辑对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="50%"
        @close="resetForm"
      >
        <el-form
          ref="memberFormRef"
          :model="memberForm"
          :rules="formRules"
          label-width="120px"
        >
          <!-- 会员卡号：添加时隐藏，编辑时只读 -->
          <el-form-item v-if="dialogTitle === '编辑会员'" label="会员卡号" prop="memberNumber">
            <el-input v-model="memberForm.memberNumber" placeholder="会员卡号" readonly></el-input>
          </el-form-item>
          
          <el-form-item label="姓名" prop="name">
            <el-input v-model="memberForm.name" placeholder="请输入姓名"></el-input>
          </el-form-item>
          
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="memberForm.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="手机号码" prop="phone">
            <el-input v-model="memberForm.phone" placeholder="请输入手机号码"></el-input>
          </el-form-item>
          
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="memberForm.email" placeholder="请输入邮箱"></el-input>
          </el-form-item>
          
          <el-form-item label="生日" prop="birthday">
            <el-date-picker
              v-model="memberForm.birthday"
              type="date"
              placeholder="请选择生日"
              :disabled-date="disabledBirthdayDate"
              style="width: 100%"
            ></el-date-picker>
          </el-form-item>
          
          <el-form-item label="地址" prop="address">
            <el-input 
              v-model="memberForm.address" 
              type="textarea" 
              rows="3"
              placeholder="请输入地址"
            ></el-input>
          </el-form-item>
          
          <el-form-item label="卡类型" prop="cardType">
            <el-select v-model="memberForm.cardType" placeholder="请选择卡类型">
              <el-option label="普通卡" :value="1"></el-option>
              <el-option label="储值卡" :value="2"></el-option>
              <el-option label="次卡" :value="3"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="会员等级" prop="cardLevel">
            <el-select v-model="memberForm.cardLevel" placeholder="请选择会员等级">
              <el-option
                v-for="level in memberLevels"
                :key="level.id"
                :label="level.name"
                :value="level.id"
              ></el-option>
            </el-select>
          </el-form-item>
          
          <!-- 入会日期：添加时隐藏，编辑时只读 -->
          <el-form-item v-if="dialogTitle === '编辑会员'" label="入会日期" prop="joinDate">
            <el-date-picker
              v-model="memberForm.joinDate"
              type="date"
              placeholder="请选择入会日期"
              style="width: 100%"
              readonly
            ></el-date-picker>
          </el-form-item>
          
          <el-form-item label="状态" prop="status">
            <el-switch v-model="memberForm.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-form-item>
          
          <el-form-item label="余额" prop="balance">
            <el-input-number
              v-model="memberForm.balance"
              :precision="2"
              :step="0.01"
              :min="0"
              placeholder="请输入余额"
              style="width: 100%"
            ></el-input-number>
          </el-form-item>
          
          <el-form-item label="备注" prop="remark">
            <el-input 
              v-model="memberForm.remark" 
              type="textarea" 
              rows="3"
              placeholder="请输入备注信息"
            ></el-input>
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import memberService, { Member, MemberLevel } from '@/services/member'

// 加载状态
const loading = ref(false)

// 会员列表
const members = ref<Member[]>([])

// 会员等级列表
const memberLevels = ref<MemberLevel[]>([])

// 搜索表单
const searchForm = ref({
  memberNumber: '',
  name: '',
  phone: '',
  cardLevel: ''
})

// 分页
const pagination = ref({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const balanceDialogVisible = ref(false)
const dialogTitle = ref('添加会员')
const memberFormRef = ref()
const balanceFormRef = ref()

// 表单数据
const memberForm = ref<Member>({
  id: undefined,
  memberNumber: '',
  name: '',
  gender: 1,
  phone: '',
  email: '',
  birthday: '',
  address: '',
  cardType: 1,
  cardLevel: 1,
  joinDate: new Date().toISOString().split('T')[0],
  lastConsumeDate: '',
  totalConsume: 0,
  totalPoints: 0,
  balance: 0,
  status: 1,
  remark: ''
})



// 表单验证规则
const formRules = {
  memberNumber: [
    { required: dialogTitle === '编辑会员', message: '请输入会员卡号', trigger: 'blur' },
    { min: 5, max: 20, message: '会员卡号长度在 5 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value) {
          // 邮箱为空时通过验证
          callback()
          return
        }
        // 邮箱格式验证
        const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
        if (!emailRegex.test(value)) {
          callback(new Error('请输入正确的邮箱格式'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  birthday: [
    { 
      validator: (rule: any, value: any, callback: any) => {
        if (!value) {
          callback()
          return
        }
        const selectedDate = new Date(value)
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        
        if (selectedDate > today) {
          callback(new Error('生日不能超过今天'))
        } else {
          callback()
        }
      }, 
      trigger: 'change' 
    }
  ],
  cardType: [
    { required: true, message: '请选择卡类型', trigger: 'change' }
  ],
  cardLevel: [
    { required: true, message: '请选择会员等级', trigger: 'change' }
  ],
  // 入会日期只在编辑时需要验证
  joinDate: [
    { required: dialogTitle === '编辑会员', message: '请选择入会日期', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载会员列表
const loadMembers = async () => {
  try {
    loading.value = true
    // 构建请求参数，正确映射前端字段到后端字段
    const params = {
      name: searchForm.value.name, // 前端name对应后端name
      phone: searchForm.value.phone, // 前端phone对应后端phone
      memberNo: searchForm.value.memberNumber, // 前端memberNumber对应后端memberNo
      levelId: searchForm.value.cardLevel, // 前端cardLevel对应后端levelId
      page: pagination.value.currentPage,
      size: pagination.value.pageSize // 后端使用size而不是limit
    }
    
    const data = await memberService.getMembers(params)
    members.value = data.list || data
    pagination.value.total = data.total || members.value.length
  } catch (error) {
    ElMessage.error('加载会员列表失败')
    console.error('Failed to load members:', error)
  } finally {
    loading.value = false
  }
}

// 加载会员等级
const loadMemberLevels = async () => {
  try {
    const data = await memberService.getMemberLevels()
    memberLevels.value = data
  } catch (error) {
    ElMessage.error('加载会员等级失败')
    console.error('Failed to load member levels:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.value.currentPage = 1
  loadMembers()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    memberNumber: '',
    name: '',
    phone: '',
    cardLevel: ''
  }
  pagination.value.currentPage = 1
  loadMembers()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size
  pagination.value.currentPage = 1
  loadMembers()
}

const handleCurrentChange = (current: number) => {
  pagination.value.currentPage = current
  loadMembers()
}

// 显示添加对话框
const showAddDialog = () => {
  dialogTitle.value = '添加会员'
  resetForm()
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (row: Member) => {
  dialogTitle.value = '编辑会员'
  // 深拷贝对象 - mapMemberFromBackend已经返回了YYYY-MM-DD格式的日期
  memberForm.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
}


    
    // 禁用生日日期（超过今天的日期）
    const disabledBirthdayDate = (time: Date) => {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      return time.getTime() > today.getTime()
    }
    
    // 重置表单
const resetForm = () => {
  memberForm.value = {
    id: undefined,
    memberNumber: '',
    name: '',
    gender: 1,
    phone: '',
    email: '',
    birthday: '',
    address: '',
    cardType: 1,
    cardLevel: 1,
    joinDate: new Date().toISOString().split('T')[0],
    lastConsumeDate: '',
    totalConsume: 0,
    totalPoints: 0,
    balance: 0,
    status: 1,
    remark: ''
  }
  // 确保在DOM元素存在时才调用resetFields
  if (memberFormRef.value && memberFormRef.value.$el && memberFormRef.value.$el.parentNode) {
    memberFormRef.value.resetFields()
  }
}

// 提交表单
const submitForm = async () => {
  if (!memberFormRef.value) return
  
  try {
    await memberFormRef.value.validate()
    
    // 格式化日期
    const formData = {
      ...memberForm.value,
      birthday: memberForm.value.birthday ? new Date(memberForm.value.birthday).toISOString() : '',
      joinDate: memberForm.value.joinDate ? new Date(memberForm.value.joinDate).toISOString() : ''
    }
    
    console.log('FormData:', formData)
    console.log('Has ID:', !!formData.id)
    
    if (formData.id) {
      // 更新会员 - 包含余额字段
      const updateData = { ...formData }
      
      console.log('Calling updateMember with ID:', updateData.id)
      await memberService.updateMember(updateData)
      ElMessage.success('更新会员成功')
    } else {
      // 添加会员 - 清空会员卡号，让后端自动生成
      const addData = { ...formData }
      addData.memberNumber = '' // 清空卡号，后端会自动生成
      
      console.log('Calling addMember')
      await memberService.addMember(addData)
      ElMessage.success('添加会员成功')
    }
    
    // 关闭对话框
    dialogVisible.value = false
    
    // 重新加载数据
    loadMembers()
  } catch (error: any) {
    console.error('Failed to save member:', error)
    
    // 处理错误信息
    if (error.message && error.message.includes('手机号已存在')) {
      // 手机号已存在的错误，不再重复显示（响应拦截器已处理）
      console.error('手机号已存在')
    } else if (error instanceof Error) {
      // 其他API错误，响应拦截器已处理，这里不再重复显示
      console.error('API错误:', error.message)
    } else {
      // 表单验证错误，Element Plus会自动显示，这里只打印日志
      console.error('表单验证错误:', error)
    }
  }
}

// 删除会员
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该会员吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await memberService.deleteMember(id)
    ElMessage.success('删除会员成功')
    
    // 重新加载数据
    loadMembers()
  } catch (error) {
    // 如果用户取消删除，不显示错误信息
    if (error !== 'cancel') {
      console.error('Failed to delete member:', error)
      ElMessage.error('删除会员失败')
    }
  }
}

// 根据会员等级ID获取等级名称
const getLevelName = (levelId: number) => {
  const level = memberLevels.value.find(l => l.id === levelId)
  return level ? level.name : '未知'
}

// 根据会员等级获取标签类型
const getLevelTagType = (levelId: number) => {
  // 简单的等级标签类型映射
  const levelOrder = memberLevels.value
    .sort((a, b) => a.minPoints - b.minPoints)
    .map(l => l.id)
  
  const index = levelOrder.indexOf(levelId)
  if (index === -1) return 'info'
  
  // 根据等级排序返回不同的标签类型
  const types = ['info', 'success', 'warning', 'danger']
  return types[index] || 'info'
}

// 生命周期钩子
onMounted(() => {
  loadMemberLevels()
  loadMembers()
})
</script>

<style scoped>
.member-container {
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

.search-area {
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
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
  
  .search-area {
    flex-wrap: wrap;
  }
}
</style>