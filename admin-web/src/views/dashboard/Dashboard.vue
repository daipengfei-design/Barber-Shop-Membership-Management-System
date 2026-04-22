<template>
    <div class="dashboard-container">
      <h2 class="title">数据概览</h2>
      
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <!-- 会员总数 -->
        <div class="stats-card" @click="navigateTo('/member')">
          <div class="stats-icon member">
            <i class="el-icon-user"></i>
          </div>
          <div class="stats-info">
            <div class="stats-value">{{ dashboardData.memberStatistics?.totalCount || 0 }}</div>
            <div class="stats-label">总会员数</div>
            <div class="stats-change">
              <span class="el-icon-caret-top"></span>
              <span>+{{ dashboardData.memberStatistics?.newCount || 0 }} 新增</span>
            </div>
          </div>
        </div>
        
        <!-- 今日预约 -->
        <div class="stats-card" @click="navigateTo('/appointment')">
          <div class="stats-icon appointment">
            <i class="el-icon-date"></i>
          </div>
          <div class="stats-info">
            <div class="stats-value">{{ dashboardData.appointmentStatistics?.todayCount || 0 }}</div>
            <div class="stats-label">今日预约</div>
            <div class="stats-change">
              <span>总预约: {{ dashboardData.appointmentStatistics?.totalCount || 0 }}</span>
            </div>
          </div>
        </div>
        
        <!-- 今日订单金额 -->
        <div class="stats-card" @click="navigateTo('/order')">
          <div class="stats-icon order">
            <i class="el-icon-shopping-cart-full"></i>
          </div>
          <div class="stats-info">
            <div class="stats-value">¥{{ (dashboardData.orderStatistics?.todayAmount || 0).toFixed(2) }}</div>
            <div class="stats-label">今日营收</div>
            <div class="stats-change">
              <span>总营收: ¥{{ (dashboardData.orderStatistics?.totalAmount || 0).toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <!-- 产品库存 -->
        <div class="stats-card" @click="navigateTo('/inventory')">
          <div class="stats-icon product">
            <i class="el-icon-goods"></i>
          </div>
          <div class="stats-info">
            <div class="stats-value">{{ dashboardData.productStatistics?.totalCount || 0 }}</div>
            <div class="stats-label">产品总数</div>
            <div class="stats-change warning">
              <span>{{ dashboardData.productStatistics?.warnCount || 0 }} 预警 | {{ dashboardData.productStatistics?.outOfStockCount || 0 }} 缺货</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 时间范围选择器 -->
      <div class="time-range-selector">
        <el-radio-group v-model="timeRange" @change="handleTimeRangeChange">
          <el-radio-button label="7">最近7天</el-radio-button>
          <el-radio-button label="30">最近30天</el-radio-button>
          <el-radio-button label="90">最近90天</el-radio-button>
        </el-radio-group>
      </div>
      
      <!-- 图表区域 -->
      <div class="charts-container">
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="subtitle">会员等级分布</h3>
            <el-button-group>
              <el-button size="small" :type="memberChartType === 'pie' ? 'primary' : ''" @click="memberChartType = 'pie'">饼图</el-button>
              <el-button size="small" :type="memberChartType === 'bar' ? 'primary' : ''" @click="memberChartType = 'bar'">柱状图</el-button>
            </el-button-group>
          </div>
          <div ref="memberChartRef" class="chart"></div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="subtitle">预约状态分布</h3>
            <el-button-group>
              <el-button size="small" :type="appointmentChartType === 'bar' ? 'primary' : ''" @click="appointmentChartType = 'bar'">柱状图</el-button>
              <el-button size="small" :type="appointmentChartType === 'line' ? 'primary' : ''" @click="appointmentChartType = 'line'">折线图</el-button>
            </el-button-group>
          </div>
          <div ref="appointmentChartRef" class="chart"></div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="subtitle">订单金额趋势</h3>
            <el-button-group>
              <el-button size="small" :type="orderChartType === 'line' ? 'primary' : ''" @click="orderChartType = 'line'">折线图</el-button>
              <el-button size="small" :type="orderChartType === 'bar' ? 'primary' : ''" @click="orderChartType = 'bar'">柱状图</el-button>
            </el-button-group>
          </div>
          <div ref="orderChartRef" class="chart"></div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <h3 class="subtitle">产品库存状态</h3>
            <el-button-group>
              <el-button size="small" :type="productChartType === 'pie' ? 'primary' : ''" @click="productChartType = 'pie'">饼图</el-button>
              <el-button size="small" :type="productChartType === 'bar' ? 'primary' : ''" @click="productChartType = 'bar'">柱状图</el-button>
            </el-button-group>
          </div>
          <div ref="productChartRef" class="chart"></div>
        </div>
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import statisticsService from '@/services/statistics'
import memberService from '@/services/member'
import type { MemberLevel } from '@/types/member'

// 路由实例
const router = useRouter()

// 图表引用
const memberChartRef = ref<HTMLElement | null>(null)
const appointmentChartRef = ref<HTMLElement | null>(null)
const orderChartRef = ref<HTMLElement | null>(null)
const productChartRef = ref<HTMLElement | null>(null)

// 图表实例
let memberChart: echarts.ECharts | null = null
let appointmentChart: echarts.ECharts | null = null
let orderChart: echarts.ECharts | null = null
let productChart: echarts.ECharts | null = null

const timeRange = ref('7') // 时间范围，默认7天
const memberChartType = ref('pie') // 会员图表类型
const appointmentChartType = ref('bar') // 预约图表类型
const orderChartType = ref('line') // 订单图表类型
const productChartType = ref('pie') // 产品图表类型

// 会员等级列表
const memberLevels = ref<MemberLevel[]>([])

// 首页统计数据
const dashboardData = ref({
  memberStatistics: {
    totalCount: 0,
    newCount: 0,
    levelDistribution: {}
  },
  appointmentStatistics: {
    totalCount: 0,
    todayCount: 0,
    statusDistribution: {}
  },
  orderStatistics: {
    totalCount: 0,
    todayCount: 0,
    totalAmount: 0,
    todayAmount: 0
  },
  productStatistics: {
    totalCount: 0,
    warnCount: 0,
    outOfStockCount: 0
  }
})

// 加载数据
const loadData = async (params?: any) => {
  try {
    // 获取会员等级列表
    const levels = await memberService.getMemberLevels()
    memberLevels.value = levels || []
    
    const data = await statisticsService.getDashboardStatistics(params)
    dashboardData.value = data
    
    // 确保数据结构完整
    if (!dashboardData.value.memberStatistics) {
      dashboardData.value.memberStatistics = {
        totalCount: 0,
        newCount: 0,
        levelDistribution: {}
      }
    }
    
    if (!dashboardData.value.appointmentStatistics) {
      dashboardData.value.appointmentStatistics = {
        totalCount: 0,
        todayCount: 0,
        statusDistribution: {}
      }
    }
    
    if (!dashboardData.value.orderStatistics) {
      dashboardData.value.orderStatistics = {
        totalCount: 0,
        todayCount: 0,
        totalAmount: 0,
        todayAmount: 0
      }
    }
    
    if (!dashboardData.value.productStatistics) {
      dashboardData.value.productStatistics = {
        totalCount: 0,
        warnCount: 0,
        outOfStockCount: 0
      }
    }
    
    // 更新图表
    updateCharts()
  } catch (error) {
    ElMessage.error('加载数据失败，请稍后重试')
    console.error('Failed to load dashboard data:', error)
  }
}

// 时间范围变化处理
const handleTimeRangeChange = (range: string) => {
  console.log('时间范围变更为:', range)
  // 将时间范围转换为数字
  const timeRangeNum = parseInt(range)
  // 根据时间范围重新获取数据
  loadData({ timeRange: timeRangeNum })
}

// 更新图表
const updateCharts = () => {
  if (!dashboardData.value) return;
  
  // 更新会员等级分布图表
  if (memberChart && dashboardData.value.memberStatistics?.levelDistribution) {
    const levelDistribution = dashboardData.value.memberStatistics.levelDistribution
    const levels = Object.keys(levelDistribution).map(Number).filter(level => level !== 5) // 过滤掉等级5（黑金会员）
    const counts = levels.map(level => levelDistribution[level.toString()]) // 根据过滤后的等级获取对应数量
    
    // 创建等级名称映射
    const levelNameMap: Record<string, string> = {}
    memberLevels.value.forEach(level => {
      // 使用levelKey作为键，因为API返回的数据中没有level字段
      const levelNum = parseInt(level.levelKey.replace('LV', ''))
      levelNameMap[levelNum.toString()] = level.name
    })
    
    // 对于没有在会员等级列表中定义的等级，使用默认名称
    const getLevelName = (level: number): string => {
      if (levelNameMap[level.toString()]) {
        return levelNameMap[level.toString()]
      }
      // 默认等级名称映射
      const defaultNames: Record<number, string> = {
        1: '普通会员',
        2: '银卡会员',
        3: '金卡会员',
        4: '钻石会员'
      }
      return defaultNames[level] || `等级${level}`
    }
    
    let memberOption: any
    
    if (memberChartType.value === 'pie') {
      memberOption = {
        tooltip: {
          trigger: 'item',
          formatter: function(params: any) {
            return `${params.name}<br/>会员数量: ${params.value} (${params.percent}%)`
          }
        },
        // 明确隐藏坐标轴，防止从柱状图切换回来时显示横轴
        xAxis: {
          show: false
        },
        yAxis: {
          show: false
        },
        legend: {
          orient: 'vertical',
          left: 10,
          data: levels.map(level => getLevelName(level))
        },
        series: [
          {
            name: '会员等级',
            type: 'pie',
            radius: ['50%', '70%'],
            center: ['60%', '50%'],
            avoidLabelOverlap: false,
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '18',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: levels.map((level, index) => ({
              value: counts[index],
              name: getLevelName(level)
            }))
          }
        ]
      }
    } else {
      memberOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>会员数量: ${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: levels.map(level => getLevelName(level))
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '会员数量',
            type: 'bar',
            data: counts,
            itemStyle: {
              color: '#409EFF'
            },
            emphasis: {
              itemStyle: {
                color: '#66b1ff'
              }
            }
          }
        ]
      }
    }
    
    // 使用notMerge参数确保完全替换配置，而不是合并配置
    memberChart.setOption(memberOption, true)
  }
  
  // 更新预约状态分布图表
  if (appointmentChart && dashboardData.value.appointmentStatistics?.statusDistribution) {
    const statusDistribution = dashboardData.value.appointmentStatistics.statusDistribution
    const statuses = Object.keys(statusDistribution).map(Number)
    const counts = Object.values(statusDistribution)
    
    // 状态名称映射
    const statusNames: Record<number, string> = {
      0: '待处理',
      1: '已确认',
      2: '已完成',
      3: '已取消'
    }
    
    let appointmentOption: any
    
    if (appointmentChartType.value === 'bar') {
      appointmentOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>预约数量: ${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: statuses.map(status => statusNames[status] || `状态${status}`)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '预约数量',
            type: 'bar',
            data: counts,
            itemStyle: {
              color: function(params: any) {
                const colorList = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C']
                return colorList[params.dataIndex % colorList.length]
              }
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
    } else {
      appointmentOption = {
        tooltip: {
          trigger: 'axis',
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>预约数量: ${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: statuses.map(status => statusNames[status] || `状态${status}`)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '预约数量',
            type: 'line',
            data: counts,
            smooth: true,
            itemStyle: {
              color: '#67C23A'
            },
            lineStyle: {
              width: 3
            },
            emphasis: {
              itemStyle: {
                color: '#85ce61',
                borderColor: '#67C23A',
                borderWidth: 2
              }
            }
          }
        ]
      }
    }
    
    appointmentChart.setOption(appointmentOption)
  }
  
  // 更新订单金额趋势图表
  if (orderChart && dashboardData.value.orderAmountTrend) {
    const orderAmountTrend = dashboardData.value.orderAmountTrend
    const dates = orderAmountTrend.map(item => item.date)
    const amounts = orderAmountTrend.map(item => item.amount)
    
    let orderOption: any
    
    if (orderChartType.value === 'line') {
      orderOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            crossStyle: {
              color: '#999'
            }
          },
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>订单金额: ¥${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: dates,
          axisPointer: {
            type: 'shadow'
          },
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}'
          }
        },
        series: [
          {
            name: '订单金额',
            type: 'line',
            data: amounts,
            smooth: true,
            areaStyle: {
              opacity: 0.3
            },
            itemStyle: {
              color: '#E6A23C'
            },
            lineStyle: {
              width: 3
            },
            emphasis: {
              itemStyle: {
                color: '#ebb563',
                borderColor: '#E6A23C',
                borderWidth: 2
              }
            }
          }
        ]
      }
    } else {
      orderOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            crossStyle: {
              color: '#999'
            }
          },
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>订单金额: ¥${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: dates,
          axisPointer: {
            type: 'shadow'
          },
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}'
          }
        },
        series: [
          {
            name: '订单金额',
            type: 'bar',
            data: amounts,
            itemStyle: {
              color: '#E6A23C'
            },
            emphasis: {
              itemStyle: {
                color: '#ebb563'
              }
            }
          }
        ]
      }
    }
    
    orderChart.setOption(orderOption)
  }
  
  // 更新产品库存状态图表
  if (productChart && dashboardData.value.productInventoryStatus) {
    const productInventoryStatus = dashboardData.value.productInventoryStatus
    const statuses = productInventoryStatus.map(item => item.status)
    const counts = productInventoryStatus.map(item => item.count)
    
    let productOption: any
    
    if (productChartType.value === 'pie') {
      productOption = {
        tooltip: {
          trigger: 'item',
          formatter: function(params: any) {
            return `${params.name}<br/>产品数量: ${params.value} (${params.percent}%)`
          }
        },
        // 明确隐藏坐标轴，防止从柱状图切换回来时显示横轴
        xAxis: {
          show: false
        },
        yAxis: {
          show: false
        },
        legend: {
          orient: 'vertical',
          left: 10,
          data: statuses
        },
        series: [
          {
            name: '库存状态',
            type: 'pie',
            radius: '70%',
            center: ['60%', '50%'],
            data: productInventoryStatus,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            animationType: 'scale',
            animationEasing: 'elasticOut',
            animationDelay: function (idx: number) {
              return Math.random() * 200;
            }
          }
        ]
      }
    } else {
      productOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: function(params: any) {
            const data = params[0]
            return `${data.name}<br/>产品数量: ${data.value}`
          }
        },
        xAxis: {
          type: 'category',
          data: statuses
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '产品数量',
            type: 'bar',
            data: counts,
            itemStyle: {
              color: function(params: any) {
                const colorList = ['#67C23A', '#E6A23C', '#F56C6C']
                return colorList[params.dataIndex % colorList.length]
              }
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
    }
    
    // 使用notMerge参数确保完全替换配置，而不是合并配置
    productChart.setOption(productOption, true)
  }
}

// 初始化图表
const initCharts = () => {
  if (memberChartRef.value) {
    if (memberChart) {
      memberChart.dispose()
    }
    memberChart = echarts.init(memberChartRef.value)
    
    // 添加点击事件
    memberChart.on('click', function(params: any) {
      if (params.componentType === 'series') {
        ElMessage.info(`会员等级: ${params.name}, 数量: ${params.value}`)
      }
    })
  }
  
  if (appointmentChartRef.value) {
    if (appointmentChart) {
      appointmentChart.dispose()
    }
    appointmentChart = echarts.init(appointmentChartRef.value)
    
    // 添加点击事件
    appointmentChart.on('click', function(params: any) {
      if (params.componentType === 'series') {
        ElMessage.info(`预约状态: ${params.name}, 数量: ${params.value}`)
      }
    })
  }
  
  if (orderChartRef.value) {
    if (orderChart) {
      orderChart.dispose()
    }
    orderChart = echarts.init(orderChartRef.value)
    
    // 添加点击事件
    orderChart.on('click', function(params: any) {
      if (params.componentType === 'series') {
        ElMessage.info(`日期: ${params.name}, 订单金额: ¥${params.value}`)
      }
    })
  }
  
  if (productChartRef.value) {
    if (productChart) {
      productChart.dispose()
    }
    productChart = echarts.init(productChartRef.value)
    
    // 添加点击事件
    productChart.on('click', function(params: any) {
      if (params.componentType === 'series') {
        ElMessage.info(`库存状态: ${params.name}, 产品数量: ${params.value}`)
      }
    })
  }
  
  // 更新图表数据
  updateCharts()
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  memberChart?.resize()
  appointmentChart?.resize()
  orderChart?.resize()
  productChart?.resize()
}

// 监听图表类型变化
watch(memberChartType, () => {
  updateCharts()
})

watch(appointmentChartType, () => {
  updateCharts()
})

watch(orderChartType, () => {
  updateCharts()
})

watch(productChartType, () => {
  updateCharts()
})

// 导航到指定页面
const navigateTo = (path: string) => {
  router.push(path)
}

// 生命周期钩子
onMounted(() => {
  // 加载数据
  loadData()
  
  // 初始化图表
  initCharts()
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

// 组件卸载前移除事件监听
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  memberChart?.dispose()
  appointmentChart?.dispose()
  orderChart?.dispose()
  productChart?.dispose()
})
</script>

<style scoped>
.dashboard-container {
  width: 100%;
  padding: 24px;
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 3px solid var(--accent-color);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stats-card {
  background: linear-gradient(135deg, var(--white) 0%, #f8f9fa 100%);
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  padding: 24px;
  transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 24px;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.stats-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
  border-color: var(--primary-color);
}

.stats-card:hover::before {
  transform: scaleX(1);
}

.stats-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: var(--white);
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.stats-icon.member {
  background: linear-gradient(135deg, #409EFF, #3a8ee6);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.stats-icon.appointment {
  background: linear-gradient(135deg, #67C23A, #52c41a);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
}

.stats-icon.order {
  background: linear-gradient(135deg, #E6A23C, #faad14);
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.4);
}

.stats-icon.product {
  background: linear-gradient(135deg, #F56C6C, #f5222d);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.4);
}

.stats-info {
  flex: 1;
  position: relative;
  z-index: 1;
}

.stats-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
  line-height: 1.1;
}

.stats-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stats-change {
  font-size: 12px;
  color: var(--success-color);
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.stats-change.warning {
  color: var(--warning-color);
}

.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.chart-card {
  background-color: var(--white);
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  padding: 24px;
  transition: all 0.3s ease;
  border: 1px solid var(--border-color);
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-card:hover {
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-shrink: 0;
}

.subtitle {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--border-color);
}

.chart {
  height: 320px;
  width: 100%;
  flex: 1;
}

.time-range-selector {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .dashboard-container {
    padding: 20px;
  }
  
  .charts-container {
    grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  }
  
  .chart {
    height: 300px;
  }
}

@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-container {
    grid-template-columns: 1fr;
  }
  
  .chart-card {
    min-height: 380px;
  }
  
  .chart {
    height: 280px;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 16px;
  }
  
  .title {
    font-size: 24px;
    margin-bottom: 24px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .stats-card {
    padding: 20px;
    gap: 16px;
  }
  
  .stats-icon {
    width: 60px;
    height: 60px;
    font-size: 24px;
  }
  
  .stats-value {
    font-size: 28px;
  }
  
  .chart-card {
    padding: 20px;
    min-height: 350px;
  }
  
  .chart {
    height: 260px;
  }
  
  .chart-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .subtitle {
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .stats-value {
    font-size: 24px;
  }
  
  .stats-label {
    font-size: 13px;
  }
  
  .chart-card {
    padding: 16px;
    min-height: 320px;
  }
  
  .chart {
    height: 240px;
  }
  
  .subtitle {
    font-size: 15px;
  }
  
  .time-range-selector {
    margin: 16px 0;
  }
  
  .time-range-selector .el-radio-group {
    display: flex;
    width: 100%;
  }
  
  .time-range-selector .el-radio-button {
    flex: 1;
  }
}
</style>