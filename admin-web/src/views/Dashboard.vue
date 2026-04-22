<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h2>数据统计</h2>
      <div class="date-range">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
        />
      </div>
    </div>

    <!-- 统计卡片区域 -->
    <div class="stats-cards">
      <div class="card">
        <div class="card-content">
          <div class="card-title">会员总数</div>
          <div class="card-value">{{ dashboardData.memberStatistics?.totalCount || 0 }}</div>
          <div class="card-subtitle">新增 {{ dashboardData.memberStatistics?.newCount || 0 }} 人</div>
        </div>
        <div class="card-icon member-icon">
          <i class="el-icon-user"></i>
        </div>
      </div>

      <div class="card">
        <div class="card-content">
          <div class="card-title">今日预约</div>
          <div class="card-value">{{ dashboardData.appointmentStatistics?.totalCount || 0 }}</div>
          <div class="card-subtitle">已完成 {{ dashboardData.appointmentStatistics?.completedCount || 0 }} 个</div>
        </div>
        <div class="card-icon appointment-icon">
          <i class="el-icon-calendar"></i>
        </div>
      </div>

      <div class="card">
        <div class="card-content">
          <div class="card-title">今日营收</div>
          <div class="card-value">¥{{ dashboardData.orderStatistics?.totalAmount || 0 }}</div>
          <div class="card-subtitle">共 {{ dashboardData.orderStatistics?.todayCount || 0 }} 笔订单</div>
        </div>
        <div class="card-icon order-icon">
          <i class="el-icon-money"></i>
        </div>
      </div>

      <div class="card">
        <div class="card-content">
          <div class="card-title">产品总数</div>
          <div class="card-value">{{ dashboardData.productStatistics?.totalCount || 0 }}</div>
          <div class="card-subtitle">库存充足</div>
        </div>
        <div class="card-icon product-icon">
          <i class="el-icon-goods"></i>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <div class="chart-item">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>会员等级分布</span>
          </div>
          <div class="chart-content">
            <el-table :data="memberLevelData" stripe style="width: 100%">
              <el-table-column prop="level" label="会员等级" />
              <el-table-column prop="count" label="人数" />
              <el-table-column prop="percentage" label="占比" />
            </el-table>
          </div>
        </el-card>
      </div>

      <div class="chart-item">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>最近订单趋势</span>
          </div>
          <div class="chart-content">
            <p>订单趋势图表将在此显示</p>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue';
import { statisticsService } from '../services/statistics';

export default defineComponent({
  name: 'Dashboard',
  setup() {
    // 日期范围
    const dateRange = ref<Date[]>([]);
    
    // 仪表盘数据
    const dashboardData = ref({
      memberStatistics: {
        totalCount: 0,
        newCount: 0,
        levelDistribution: []
      },
      appointmentStatistics: {
        totalCount: 0,
        completedCount: 0
      },
      orderStatistics: {
        totalCount: 0,
        todayCount: 0,
        totalAmount: 0
      },
      productStatistics: {
        totalCount: 0
      }
    });

    // 会员等级分布数据
    const memberLevelData = ref([]);

    // 加载仪表盘数据
    const loadDashboardData = async () => {
      try {
        console.log('开始加载仪表盘数据...');
        const params = {
          startDate: dateRange.value[0] ? dateRange.value[0].toISOString() : undefined,
          endDate: dateRange.value[1] ? dateRange.value[1].toISOString() : undefined
        };
        
        console.log('请求参数:', params);
        const response = await statisticsService.getDashboardStatistics(params);
        console.log('仪表盘数据响应:', response);
        
        // 确保数据结构完整
        dashboardData.value = {
          memberStatistics: response.memberStatistics || {
            totalCount: 0,
            newCount: 0,
            levelDistribution: []
          },
          appointmentStatistics: response.appointmentStatistics || {
            totalCount: 0,
            completedCount: 0
          },
          orderStatistics: response.orderStatistics || {
            totalCount: 0,
            todayCount: 0,
            totalAmount: 0
          },
          productStatistics: response.productStatistics || {
            totalCount: 0
          }
        };
        
        console.log('设置后的仪表盘数据:', dashboardData.value);
        
        // 处理会员等级分布数据
        if (dashboardData.value.memberStatistics?.levelDistribution) {
          const total = dashboardData.value.memberStatistics.totalCount || 0;
          // 将Map转换为数组格式
          const levelData = [];
          for (const [level, count] of Object.entries(dashboardData.value.memberStatistics.levelDistribution)) {
            levelData.push({
              level: parseInt(level),
              count: count as number
            });
          }
          
          memberLevelData.value = levelData.map((item: any) => ({
            level: `等级${item.level}`,
            count: item.count,
            percentage: total > 0 ? `${((item.count / total) * 100).toFixed(1)}%` : '0%'
          }));
        }
      } catch (error) {
        console.error('加载仪表盘数据失败:', error);
      }
    };

    // 日期范围变化处理
    const handleDateChange = () => {
      loadDashboardData();
    };

    // 组件挂载时加载数据
    onMounted(() => {
      loadDashboardData();
    });

    return {
      dateRange,
      dashboardData,
      memberLevelData,
      handleDateChange
    };
  }
});
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.dashboard-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.card {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px 0 rgba(0, 0, 0, 0.15);
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.card-subtitle {
  font-size: 12px;
  color: #909399;
}

.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 24px;
  color: #fff;
}

.member-icon {
  background-color: #67c23a;
}

.appointment-icon {
  background-color: #e6a23c;
}

.order-icon {
  background-color: #f56c6c;
}

.product-icon {
  background-color: #409eff;
}

.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-item {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #303133;
}

.chart-content {
  padding: 20px;
  min-height: 200px;
}
</style>