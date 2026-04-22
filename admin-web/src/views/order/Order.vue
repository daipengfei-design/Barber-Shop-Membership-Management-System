<template>
    <!-- 筛选区域 -->
    <div class="filter-bar">
      <el-form :inline="true" size="small">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" style="width: 180px"></el-input>
        </el-form-item>
        <el-form-item label="会员电话">
          <el-input v-model="queryParams.memberPhone" placeholder="请输入会员电话" style="width: 180px"></el-input>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.status" placeholder="请选择订单状态" style="width: 150px">
            <el-option label="待支付" :value="1"></el-option>
            <el-option label="已支付" :value="2"></el-option>
            <el-option label="已完成" :value="3"></el-option>
            <el-option label="已取消" :value="4"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 订单列表 -->
    <el-table v-loading="loading" :data="orderList" style="width: 100%">
      <el-table-column prop="orderNumber" label="订单号" width="180"></el-table-column>
      <el-table-column prop="memberName" label="会员姓名" width="100"></el-table-column>
      <el-table-column prop="memberPhone" label="联系电话" width="120"></el-table-column>
      <el-table-column label="订单金额" width="100">
        <template #default="scope">
          <span>¥{{ scope.row.totalPrice?.toFixed(2) || '0.00' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="支付状态" width="100">
        <template #default="scope">
          <el-tag
            :type="scope.row.status === 2 || scope.row.status === 3 ? 'success' : 'warning'"
          >
            {{ scope.row.status === 2 || scope.row.status === 3 ? '已支付' : '未支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" width="100">
        <template #default="scope">
          <el-tag
            :type="getOrderStatusType(scope.row.status)"
          >
            {{ getOrderStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
      <el-table-column prop="cashierName" label="操作人" width="100"></el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">
            查看详情
          </el-button>
          <el-button
            v-if="scope.row.status === 1"
            size="small"
            type="success"
            @click="handleComplete(scope.row)"
          >
            完成订单
          </el-button>
          <el-button
            v-if="scope.row.status === 1"
            size="small"
            type="danger"
            @click="handleCancel(scope.row)"
          >
            取消订单
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-header">
          <div class="detail-item">
            <label>订单号：</label>
            <span>{{ currentOrder.orderNumber }}</span>
          </div>
          <div class="detail-item">
            <label>会员姓名：</label>
            <span>{{ currentOrder.memberName }}</span>
          </div>
          <div class="detail-item">
            <label>联系电话：</label>
            <span>{{ currentOrder.memberPhone }}</span>
          </div>
          <div class="detail-item">
            <label>创建时间：</label>
            <span>{{ currentOrder.createTime }}</span>
          </div>
        </div>

        <div class="detail-body">
          <h4>订单项目</h4>
          <el-table :data="currentOrderDetails" border style="margin-bottom: 20px">
            <el-table-column prop="itemName" label="项目名称" width="200"></el-table-column>
            <el-table-column prop="type" label="项目类型" width="100">
              <template #default="scope">
                {{ scope.row.type === 1 ? '服务' : '产品' }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80"></el-table-column>
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.unitPrice?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="100">
              <template #default="scope">
                ¥{{ scope.row.totalPrice?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
          </el-table>

          <div class="detail-footer">
            <div class="total-amount">
              <label>订单金额：</label>
              <span class="amount">¥{{ currentOrder?.totalPrice?.toFixed(2) || '0.00' }}</span>
            </div>
            <div class="detail-item">
              <label>消费金额：</label>
              <span>¥{{ currentOrder?.payAmount?.toFixed(2) || '0.00' }}</span>
            </div>
            <div class="detail-item">
              <label>支付方式：</label>
              <span>{{ getPaymentMethodText(currentOrder?.payType) || '未支付' }}</span>
            </div>
            <div class="detail-item">
              <label>支付状态：</label>
              <span>{{ currentOrder?.status === 2 || currentOrder?.status === 3 ? '已支付' : '未支付' }}</span>
            </div>
            <div class="detail-item">
              <label>订单状态：</label>
              <el-tag
                :type="getOrderStatusType(currentOrder?.status)"
              >
                {{ getOrderStatusText(currentOrder?.status) }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { OrderService } from '@/services/order'
import type { Order } from '@/services/order'
import { ElMessage } from 'element-plus'

const orderService = new OrderService()

// 加载状态
const loading = ref(false)
// 订单列表
const orderList = ref<Order[]>([])
// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 查询参数
const queryParams = reactive({
  orderNo: '',
  memberPhone: '',
  status: '',
  startTime: '',
  endTime: ''
})

// 日期范围
const dateRange = ref<[Date, Date] | null>(null)

// 详情对话框
const detailDialogVisible = ref(false)
const currentOrder = ref<Order | null>(null)
const currentOrderDetails = ref<any[]>([])

// 获取订单列表
const getOrderList = async () => {
  loading.value = true
  try {
    // 设置日期范围
    if (dateRange.value) {
      queryParams.startTime = dateRange.value[0].toISOString()
      queryParams.endTime = dateRange.value[1].toISOString()
    } else {
      queryParams.startTime = ''
      queryParams.endTime = ''
    }

    const response = await orderService.getOrders({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      ...queryParams
    })
    orderList.value = response.list
    total.value = response.total
  } catch (error) {
    ElMessage.error('获取订单列表失败')
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getOrderList()
}

// 重置查询
const resetQuery = () => {
  Object.assign(queryParams, {
    orderNo: '',
    memberPhone: '',
    status: ''
  })
  dateRange.value = null
  currentPage.value = 1
  getOrderList()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size
  getOrderList()
}

// 当前页变化
const handleCurrentChange = (page: number) => {
  currentPage.value = page
  getOrderList()
}

// 查看订单详情
const handleView = async (order: Order) => {
  try {
    if (order.id) {
      const orderDetail = await orderService.getOrderDetail(order.id)
      currentOrder.value = orderDetail.order
      currentOrderDetails.value = orderDetail.orderDetails
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取订单详情失败')
    console.error('获取订单详情失败:', error)
  }
}

// 完成订单
const handleComplete = async (order: Order) => {
  try {
    if (order.id) {
      await orderService.updateOrderStatus(order.id, 2) // 2表示已完成
      ElMessage.success('订单已完成')
      getOrderList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
    console.error('完成订单失败:', error)
  }
}

// 取消订单
const handleCancel = async (order: Order) => {
  try {
    if (order.id) {
      await orderService.updateOrderStatus(order.id, 3) // 3表示已取消
      ElMessage.success('订单已取消')
      getOrderList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
    console.error('取消订单失败:', error)
  }
}

// 获取支付方式文本
const getPaymentMethodText = (payType?: number) => {
  switch (payType) {
    case 1:
      return '现金'
    case 2:
      return '微信'
    case 3:
      return '支付宝'
    default:
      return ''
  }
}

// 获取订单状态样式
const getOrderStatusType = (status: number) => {
  switch (status) {
    case 1:
      return 'warning'
    case 2:
      return 'info'
    case 3:
      return 'success'
    case 4:
      return 'danger'
    default:
      return ''
  }
}

// 获取订单状态文本
const getOrderStatusText = (status: number) => {
  switch (status) {
    case 1:
      return '待支付'
    case 2:
      return '已支付'
    case 3:
      return '已完成'
    case 4:
      return '已取消'
    default:
      return status.toString()
  }
}

// 初始化
onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.filter-bar {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.order-detail {
  .detail-header {
    display: flex;
    flex-wrap: wrap;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;

    .detail-item {
      margin-right: 30px;
      margin-bottom: 10px;
      label {
        font-weight: bold;
        margin-right: 5px;
      }
    }
  }

  .detail-body {
    .detail-footer {
      display: flex;
      flex-wrap: wrap;
      justify-content: flex-end;
      align-items: center;
      padding-top: 15px;
      border-top: 1px solid #ebeef5;

      .detail-item {
        margin-left: 30px;
        margin-bottom: 10px;
        label {
          font-weight: bold;
          margin-right: 5px;
        }
      }

      .total-amount {
        margin-right: auto;
        margin-left: 0;
        label {
          font-weight: bold;
          margin-right: 5px;
        }
        .amount {
          font-size: 18px;
          font-weight: bold;
          color: #e6a23c;
        }
      }
    }
  }
}
</style>