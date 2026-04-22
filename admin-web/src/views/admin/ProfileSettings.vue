<template>
  <div class="profile-settings">
    <h2 class="page-title">个人设置</h2>
    
    <el-card class="profile-card">
      <!-- 头像设置区域 -->
      <div class="avatar-section">
        <div class="avatar-container">
          <el-avatar :size="120" class="user-avatar">
            <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="用户头像" />
            <span v-else>{{ userInfo.realName?.charAt(0) || userInfo.username?.charAt(0) || 'A' }}</span>
          </el-avatar>
          <div class="avatar-upload-btn">
            <el-button type="primary" size="small" @click="triggerAvatarUpload">
              <el-icon><Upload /></el-icon> 更换头像
            </el-button>
            <input 
              ref="avatarInput" 
              type="file" 
              accept="image/*" 
              style="display: none" 
              @change="handleAvatarSelect"
            />
          </div>
        </div>
        <p class="avatar-hint">支持JPG、PNG、GIF格式，文件大小不超过2MB</p>
      </div>
      
      <!-- 个人信息表单 -->
      <el-form 
        ref="userFormRef"
        :model="userInfo" 
        :rules="formRules" 
        label-width="120px"
        class="profile-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userInfo.username" disabled placeholder="用户名" />
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userInfo.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="userInfo.gender">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存修改</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { getCurrentUser, updateAdminUser, checkPhoneExists } from '@/services/adminUser'
import type { AdminUser } from '@/services/adminUser'
import request from '@/utils/request'
import { useAuthStore } from '@/stores/auth'

// 认证状态管理
const authStore = useAuthStore()

// 表单引用
const userFormRef = ref()
const avatarInput = ref<HTMLInputElement>()

// 用户信息
const userInfo = reactive<Partial<AdminUser>>({
  id: undefined,
  username: '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  gender: 0
})

// 原始用户信息，用于比较是否修改
const originalUserInfo = ref<Partial<AdminUser>>({})

// 表单验证规则
const formRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const response = await getCurrentUser()
    if (response && response.data) {
      Object.assign(userInfo, response.data)
      // 保存原始用户信息用于比较
      originalUserInfo.value = { ...response.data }
    }
  } catch (error) {
    ElMessage.error('加载用户信息失败')
    console.error('Failed to load user info:', error)
  }
}

// 触发头像上传
const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

// 处理头像选择
const handleAvatarSelect = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  
  if (!file) return
  
  // 验证文件大小（2MB）
  const maxSize = 2 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过2MB')
    input.value = ''
    return
  }
  
  // 验证文件类型
  const validTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!validTypes.includes(file.type)) {
    ElMessage.error('只支持JPG、PNG、GIF格式的图片')
    input.value = ''
    return
  }
  
  // 上传头像
  try {
    const formData = new FormData()
    formData.append('file', file)
    
    const response = await request({
      url: '/admin/user/upload/avatar',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.code === 200) {
      userInfo.avatar = response.data.avatar
      // 更新authStore中的用户信息
      if (authStore.userInfo) {
        authStore.userInfo.avatar = response.data.avatar
      }
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(response.message || '头像上传失败')
    }
  } catch (error) {
    ElMessage.error('头像上传失败')
    console.error('Failed to upload avatar:', error)
  } finally {
    input.value = ''
  }
}

// 手机号唯一性检查
const checkPhoneUnique = async (phone: string) => {
  if (!phone || phone === userInfo.phone) {
    return true // 手机号为空或未修改，不需要检查
  }
  
  try {
    const response = await checkPhoneExists(phone)
    // 如果返回true表示手机号已存在，返回false表示唯一
    return !response.data
  } catch (error) {
    console.error('检查手机号唯一性失败:', error)
    return true // 检查失败时默认允许提交，由后端做最终验证
  }
}

// 保存修改
const handleSave = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    
    // 检查手机号唯一性
    if (userInfo.phone && originalUserInfo.value.phone !== userInfo.phone) {
      const isPhoneUnique = await checkPhoneUnique(userInfo.phone)
      if (!isPhoneUnique) {
        ElMessage.error('该手机号已被其他用户使用，请更换后重试')
        return
      }
    }
    
    const response = await updateAdminUser(userInfo as AdminUser)
    
    if (response.code === 200) {
      // 更新authStore中的用户信息
      if (authStore.userInfo) {
        Object.assign(authStore.userInfo, userInfo)
      }
      // 更新原始用户信息
      originalUserInfo.value = { ...userInfo }
      ElMessage.success('保存成功')
    } else {
      // 根据不同的错误类型显示不同的提示
      if (response.message && response.message.includes('手机号已存在')) {
        ElMessage.error('该手机号已被其他用户使用，请更换后重试')
      } else if (response.message && response.message.includes('用户名已存在')) {
        ElMessage.error('该用户名已被其他用户使用，请更换后重试')
      } else if (response.message && response.message.includes('邮箱已存在')) {
        ElMessage.error('该邮箱已被其他用户使用，请更换后重试')
      } else {
        ElMessage.error(response.message || '保存失败')
      }
    }
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('Failed to save user info:', error)
  }
}

// 取消操作
const handleCancel = () => {
  loadUserInfo()
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-settings {
  padding: 20px;
}

.page-title {
  margin-bottom: 20px;
  color: var(--text-primary);
  font-size: 20px;
  font-weight: 600;
}

.profile-card {
  background-color: var(--white);
  border-radius: 8px;
  padding: 24px;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
}

.avatar-container {
  margin-bottom: 10px;
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
  font-weight: 600;
  color: var(--white);
  margin-bottom: 10px;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-btn {
  margin-top: 10px;
}

.avatar-hint {
  color: var(--text-muted);
  font-size: 12px;
  margin-top: 10px;
}

.profile-form {
  max-width: 600px;
}

.el-form-item {
  margin-bottom: 24px;
}

.el-form-item__label {
  font-weight: 500;
  color: var(--text-primary);
}
</style>