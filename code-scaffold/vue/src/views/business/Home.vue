<template>
  <div class="home-container">
    <div class="welcome-section">
      <h1>欢迎来到商家管理后台</h1>
      <p class="subtitle">管理您的店铺商品和订单</p>
    </div>

   <!-- <div class="stats-container">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="el-icon-goods"></i>
        </div>
        <div class="stat-content">
          <div class="stat-title">商品总数</div>
          <div class="stat-value">{{ stats.totalGoods }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <i class="el-icon-document"></i>
        </div>
        <div class="stat-content">
          <div class="stat-title">待处理订单</div>
          <div class="stat-value">{{ stats.pendingOrders }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <i class="el-icon-sold-out"></i>
        </div>
        <div class="stat-content">
          <div class="stat-title">已售商品</div>
          <div class="stat-value">{{ stats.soldGoods }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <i class="el-icon-coin"></i>
        </div>
        <div class="stat-content">
          <div class="stat-title">总收入</div>
          <div class="stat-value">¥{{ stats.totalIncome }}</div>
        </div>
      </div>
    </div>-->
  </div>
</template>

<script>
export default {
  name: 'BusinessHome',
  data() {
    return {
      stats: {
        totalGoods: 0,
        pendingOrders: 0,
        soldGoods: 0,
        totalIncome: 0
      }
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    loadStats() {
      // 这里可以调用后端接口获取统计数据
      // 暂时使用模拟数据
      this.stats = {
        totalGoods: 50,
        pendingOrders: 12,
        soldGoods: 156,
        totalIncome: 15680.00
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.welcome-section {
  margin-bottom: 40px;
}

.welcome-section h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 16px;
  color: #909399;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon i {
  font-size: 28px;
  color: #fff;
}

.stat-content {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
</style>
