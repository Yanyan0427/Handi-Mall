<script>
export default {
  name: "Cart"
}
</script>

<template>
  <div style="margin: 10px auto; min-height: 90vh; width: 70%">
    <div>
      <h1 style="border-left: 5px solid #ff6700; padding-left: 7px; font-size: 22px; color: #303133;">
        我的购物车
      </h1>
    </div>

    <div v-if="carts.length > 0">
      <el-table :data="carts" style="width: 100%; margin-top: 20px" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="goods.name" label="商品名称" width="300"></el-table-column>
        <el-table-column label="商品图片" width="150">
          <template slot-scope="scope">
            <el-image
                style="width: 100px; height: 100px"
                :src="scope.row.goods.cover"
                fit="cover"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="goods.price" label="单价" width="120">
          <template slot-scope="scope">
            <span style="color: #ff6700; font-weight: bold">￥{{ scope.row.goods.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template slot-scope="scope">
            <el-input-number
                v-model="scope.row.nums"
                :min="1"
                :max="scope.row.goods.store"
                size="small"
                @change="updateNum(scope.row)"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="小计" width="150">
          <template slot-scope="scope">
            <span style="color: #ff6700; font-weight: bold">
              ￥{{ (scope.row.goods.price * scope.row.nums).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="text" style="color: orangered" @click="del(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; text-align: right">
        <div style="font-size: 18px; margin-bottom: 10px">
          总计：<span style="color: #ff6700; font-weight: bold; font-size: 24px">￥{{ totalPrice }}</span>
        </div>
        <el-button type="primary" @click="checkout">结算</el-button>
      </div>
    </div>

    <div v-if="carts.length == 0">
      <el-empty :image-size="300" :image="require('@/assets/empty.svg')" description="购物车空空如也~"></el-empty>
    </div>
  </div>
</template>

<script>
export default {
  name: "Cart",
  data() {
    return {
      carts: [],
      totalPrice: 0,
      selectedCarts: []
    };
  },
  created() {
    this.loadCart();
  },
  methods: {
    loadCart() {
      this.$request.get('/cart/selectPage', {
        params: {
          pageNum: 1,
          pageSize: 100
        }
      }).then(res => {
        if (res && res.data && res.data.records) {
          this.carts = res.data.records.map(cart => ({
            ...cart,
            selected: false
          }));
          this.calculateTotal();
        } else {
          this.carts = [];
          this.$message.error('获取购物车数据失败');
        }
      }).catch(error => {
        console.error('加载购物车失败:', error);
        this.carts = [];
        this.$message.error('加载购物车失败');
      });
    },
    updateNum(row) {
      this.$request.put('/cart/update', row).then(res => {
        if (res.code === '200') {
          this.$notify.success({title: '成功', message: '数量已更新', showClose: false, duration: 2000});
          this.calculateTotal();
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
      });
    },
    del(row) {
      this.$confirm('确定要删除该商品吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$request.delete('/cart/delete?id=' + row.id).then(res => {
          if (res.code === '200') {
            this.$notify.success({title: '成功', message: '已删除', showClose: false, duration: 2000});
            this.loadCart();
          } else {
            this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
          }
        });
      }).catch(() => {});
    },
    calculateTotal() {
      this.totalPrice = 0;
      this.selectedCarts.forEach(item => {
        if (item.goods) {
          this.totalPrice += item.goods.price * item.nums;
        }
      });
      this.totalPrice = this.totalPrice.toFixed(2);
    },
    handleSelectionChange(selection) {
      this.selectedCarts = selection;
      this.calculateTotal();
    },
    checkout() {
      if (this.selectedCarts.length === 0) {
        this.$message.warning('请先选择要结算的商品')
        return
      }

      // 获取选中商品的ID列表
      const cartIds = this.selectedCarts.map(cart => cart.id)

      // 调用后端结算接口
      this.$request.post('/cart/settleSelected', cartIds).then(res => {
        if (res.code === '200') {
          this.$notify.success({title: '成功', message: '下单成功，请尽快支付', showClose: false, duration: 2000})
          // 重新加载购物车
          this.loadCart()
          // 跳转到订单页面
          this.$router.push('/front/orders')
        } else {
          this.$notify.error({title: '失败', message: res.msg || '下单失败', showClose: false, duration: 2000})
        }
      }).catch(error => {
        console.error('结算失败:', error)
        this.$notify.error({title: '失败', message: '下单失败，请稍后重试', showClose: false, duration: 2000})
      })
    }
  }
};
</script>

<style scoped>
</style>
