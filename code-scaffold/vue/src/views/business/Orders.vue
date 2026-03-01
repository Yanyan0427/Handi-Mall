<template>
  <div class="orders-container">
    <div class="header">
      <h2>订单管理</h2>
    </div>

    <div class="search-section">
      <el-input v-model="name" placeholder="请输入商品名称" style="width: 200px" clearable></el-input>
      <el-input v-model="orderNo" placeholder="请输入订单号" style="width: 200px" clearable></el-input>
      <el-select v-model="state" placeholder="请选择订单状态" style="width: 150px" clearable>
        <el-option label="待支付" value="待支付"></el-option>
        <el-option label="已支付" value="已支付"></el-option>
        <el-option label="已发货" value="已发货"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
      </el-select>
      <el-button type="primary" @click="load" icon="el-icon-search">搜索</el-button>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
      <el-table-column prop="name" label="商品名称"></el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="nums" label="数量" width="100"></el-table-column>
      <el-table-column prop="userName" label="买家姓名" width="120"></el-table-column>
      <el-table-column prop="userPhone" label="买家电话" width="130"></el-table-column>
      <el-table-column prop="userAddress" label="收货地址" min-width="200"></el-table-column>
      <el-table-column prop="state" label="订单状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStateType(scope.row.state)">
            {{ scope.row.state }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="time" label="下单时间" width="180"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button 
            size="mini" 
            type="primary" 
            @click="handleShip(scope.row)"
            :disabled="scope.row.state !== '已支付'">
            发货
          </el-button>
          <el-button 
            size="mini" 
            type="success"
            @click="handleComplete(scope.row)"
            :disabled="scope.row.state !== '已发货'">
            完成
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
  </div>
</template>

<script>
export default {
  name: 'BusinessOrders',
  data() {
    return {
      tableData: [],
      name: '',
      orderNo: '',
      state: '',
      pageNum: 1,
      pageSize: 10,
      total: 0
    }
  },
  mounted() {
    this.load()
  },
  methods: {
    load() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      this.$request.get('/orders/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          name: this.name,
          orderNo: this.orderNo,
          businessId: user.id,
          state: this.state
        }
      }).then(res => {
        if (res.code === '200') {
          this.tableData = res.data.records
          this.total = res.data.total
        }
      })
    },
    handleShip(row) {
      this.$confirm('确定要发货吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$request.put('/orders/update', {
          ...row,
          state: '已发货'
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('发货成功')
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    handleComplete(row) {
      this.$confirm('确定要完成订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$request.put('/orders/update', {
          ...row,
          state: '已完成'
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('订单已完成')
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    getStateType(state) {
      const typeMap = {
        '待支付': 'warning',
        '已支付': 'success',
        '已发货': 'primary',
        '已完成': 'info'
      }
      return typeMap[state] || ''
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.load()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.load()
    }
  }
}
</script>

<style scoped>
.orders-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  color: #303133;
}

.search-section {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
