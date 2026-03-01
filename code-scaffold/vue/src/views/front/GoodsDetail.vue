<template>
  <div style="width: 60%;min-height: 90vh;margin: 10px auto">
    <!-- 原有商品详情内容 -->
    <div style="display: flex">
      <div style="flex: 4">
        <el-image v-if="goods.cover" style="width: 400px; height: 300px" :src="goods.cover" fit="cover" :preview-src-list="[goods.cover]"></el-image>
      </div>
      <div style="flex: 6">
        <div style="padding: 0 15px">
          <b style="font-size: 20px;color: #303133;">{{goods.name}}</b>
        </div>
        <div style="padding: 0 15px;margin-top: 10px;">
          <p style="font-size: 11px;color: #606266;line-height: 17px;">{{goods.descr}}</p>
          <div style="border-bottom: 1px dashed #eaeaea;margin-top: 10px"></div>
        </div>
        <div style="display: flex;padding: 0 15px;margin-top: 20px;align-items: center">
          <div>
            <span style="font-size: 11px;color: #606266">价格：</span>
            <span style="font-size: 17px;color: #ff6700;font-weight: bold">￥{{goods.price}}</span>
          </div>
          <div style="margin-left: 20px">
            <span style="font-size: 11px;color: #606266">库存：{{goods.store}}</span>
          </div>
          <div style="margin-left: 20px">
            <span style="font-size: 11px;color: #606266">累计热销：{{goods.sales}}</span>
          </div>
        </div>
        <div style="padding: 0 15px;margin-top: 20px">
          <span style="font-size: 11px;color: #606266">上架时间：{{goods.date}}</span>
        </div>
        <div style="display: flex;padding: 0 15px;margin-top: 15px;gap: 20px">
          <div>
            <el-input-number v-model="num" @change="handleChange" :min="1" :max="10" label="描述文字"></el-input-number>
          </div>
          <div>
            <el-button type="primary" style="width: 180px" @click="buy">立即购买</el-button>
          </div>
          <div>
            <el-button :type="isCollect ? 'danger' : 'warning'" style="width: 180px" @click="collect">{{isCollect ? '已收藏' : '收藏'}}</el-button>
          </div>
          <div>
            <el-button type="warning" style="width: 180px" @click="addToCart">加入购物车</el-button>
          </div>
        </div>
      </div>
    </div>

    <div style="margin-top: 30px">
      <el-card>
        <el-tabs v-model="activeName" type="card" @tab-click="handleClick">
          <el-tab-pane label="详细介绍" name="goods">
            <div class="w-e-text" v-html="goods.content"></div>
          </el-tab-pane>
          <el-tab-pane label="购买须知" name="notice">
            <div style="padding: 25px;">
              <h3 style="color: #333;margin: 15px 0;">购买说明</h3>
              <div>
                <div style="margin: 10px 0;color: #666;">1、正品保证</div>
                <div style="margin: 10px 0;color: #666;">2、7天无理由退货</div>
                <div style="margin: 10px 0;color: #666;">3、全国包邮</div>
                <div style="margin: 10px 0;color: #666;">4、售后无忧</div>
              </div>
            </div>
          </el-tab-pane>
          <!-- 新增评价标签页 -->
          <el-tab-pane label="商品评价" name="comments">
            <div v-if="comments.length === 0" style="text-align: center; padding: 20px; color: #999">
              暂无评价
            </div>
            <div v-else>
              <div v-for="comment in comments" :key="comment.id" style="border-bottom: 1px solid #eee; padding: 15px 0">
                <div style="display: flex; align-items: center; margin-bottom: 10px">
                  <el-avatar :src="comment.userAvatar" :size="40" style="margin-right: 10px"></el-avatar>
                  <div>
                    <div style="font-weight: bold">{{ comment.userName }}</div>
                    <div style="font-size: 12px; color: #999">{{ formatTime(comment.time) }}</div>
                  </div>
                  <div style="margin-left: auto">
                    <el-rate v-model="comment.score" disabled show-score text-color="#ff9900"></el-rate>
                  </div>
                </div>
                <div style="margin-bottom: 10px">{{ comment.content }}</div>

                <!-- 评价回复 -->
                <div v-if="comment.replies && comment.replies.length > 0" style="background: #f5f7fa; padding: 10px; border-radius: 4px; margin-top: 10px">
                  <div v-for="reply in comment.replies" :key="reply.id" style="margin-bottom: 10px">
                    <div style="display: flex; align-items: center; margin-bottom: 5px">
                      <span style="font-weight: bold; margin-right: 5px">{{ reply.userName }}</span>
                      <el-tag size="mini" :type="reply.userRole === 'ADMIN' ? 'danger' : 'primary'">{{ reply.userRole === 'ADMIN' ? '管理员' : '商家' }}</el-tag>
                      <span style="font-size: 12px; color: #999; margin-left: 10px">{{ formatTime(reply.time) }}</span>
                    </div>
                    <div>{{ reply.content }}</div>
                  </div>
                </div>

                <!-- 回复按钮 -->
                <div v-if="user.role === 'BUSINESS' || user.role === 'ADMIN'" style="margin-top: 10px">
                  <el-button size="mini" type="primary" @click="showReplyDialog(comment)">回复</el-button>
                </div>
              </div>
            </div>

            <!-- 分页 -->
            <div style="margin-top: 20px; text-align: center">
              <el-pagination
                  background
                  layout="prev, pager, next"
                  :current-page="commentPageNum"
                  :page-size="commentPageSize"
                  :total="commentTotal"
                  @current-change="handleCommentPageChange">
              </el-pagination>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>

    <!-- 回复对话框 -->
    <el-dialog title="回复评价" :visible.sync="replyDialogVisible" width="40%">
      <el-form :model="replyForm">
        <el-form-item>
          <el-input type="textarea" v-model="replyForm.content" :rows="4" placeholder="请输入回复内容"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="replyDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReply">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "GoodsDetail",
  data(){
    return{
      id: this.$route.query.id,
      goods: {},
      num: 1,
      activeName: 'goods',
      user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {},
      isCollect: false,
      // 评价相关数据
      comments: [],
      commentPageNum: 1,
      commentPageSize: 5,
      commentTotal: 0,
      replyDialogVisible: false,
      replyForm: {
        commentId: null,
        content: ''
      },
      currentComment: null
    }
  },
  created() {
    this.loadGoods()
    this.loadComments()
  },
  methods:{
    loadGoods(){
      this.$request.get('/goods/selectById?id=' + this.id).then(res => {
        this.goods = res.data
        this.isCollect = this.goods.isCollect
      })
    },
    loadComments() {
      this.$request.get('/comment/goods/' + this.id, {
        params: {
          pageNum: this.commentPageNum,
          pageSize: this.commentPageSize
        }
      }).then(res => {
        if (res.code === '200') {
          this.comments = res.data
          this.commentTotal = res.data.length // 简化处理，实际应该从后端返回总数
        }
      })
    },
    handleCommentPageChange(pageNum) {
      this.commentPageNum = pageNum
      this.loadComments()
    },
    showReplyDialog(comment) {
      this.currentComment = comment
      this.replyForm.commentId = comment.id
      this.replyForm.content = ''
      this.replyDialogVisible = true
    },
    submitReply() {
      if (!this.replyForm.content) {
        this.$message.warning('请输入回复内容')
        return
      }

      this.$request.post('/commentReply/add', this.replyForm).then(res => {
        if (res.code === '200') {
          this.$message.success('回复成功')
          this.replyDialogVisible = false
          this.loadComments()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    handleChange(value) {
      this.num = value;
      console.log(this.num)
    },
    handleClick(tab, event) {
      console.log(tab, event);
      // 切换到评价标签时加载评价数据
      if (tab.name === 'comments') {
        this.loadComments()
      }
    },
    formatTime(time) {
      if (!time) return ''
      // 如果已经是正确格式，直接返回
      if (typeof time === 'string' && time.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) {
        return time
      }
      // 如果是数组格式 [year, month, day, hour, minute, second]
      if (Array.isArray(time) && time.length >= 6) {
        const year = time[0]
        const month = String(time[1]).padStart(2, '0')
        const day = String(time[2]).padStart(2, '0')
        const hours = String(time[3]).padStart(2, '0')
        const minutes = String(time[4]).padStart(2, '0')
        const seconds = String(time[5]).padStart(2, '0')
        return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
      }
      // 处理其他时间格式
      const date = new Date(time)
      if (isNaN(date.getTime())) {
        // 如果无法解析，直接返回原值
        return time
      }
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    },
    collect(){
      const data = {goodsId: this.goods.id}
      this.$request.post('/collect/add',data).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '收藏成功', showClose: false, duration: 2000});
          this.isCollect = true
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
          this.isCollect = false
        }
        this.loadGoods()
      })
    },
    buy(){
      const data = {
        name: this.goods.name,
        goodsId: this.goods.id,
        price: this.goods.price * this.num,
        nums: this.num,
        userName: this.user.username,
        userPhone: this.user.phone,
        userAddress: this.user.address,
        userId: this.user.id
      }
      this.$request.post('/orders/add',data).then(res => {
        if (res.code == '200'){
          this.$notify.success({title: '成功', message: '下单成功，请尽快支付', showClose: false, duration: 2000});
          this.$router.push('/front/orders')
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    addToCart() {
      const cart = {
        goodsId: this.goods.id,
        nums: 1
      };
      this.$request.post('/cart/add', cart).then(res => {
        if (res.code === '200') {
          this.$notify.success({title: '成功', message: '已加入购物车', showClose: false, duration: 2000});
        } else {
          this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
        }
      });
    }
  }
}
</script>

<style scoped>

</style>
