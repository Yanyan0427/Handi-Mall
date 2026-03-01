<script>
export default {
  name: "Comment"
}
</script>

<template>
  <div>
    <el-card>
      <div style="margin-bottom: 10px">
        <el-input style="width: 200px;margin: 0 5px" placeholder="查询商品名称" v-model="goodsName"></el-input>
        <el-input style="width: 200px;margin: 0 5px" placeholder="查询用户名" v-model="userName"></el-input>
        <el-button type="success" plain @click="load(1)">查询</el-button>
        <el-button type="info" plain @click="reset">重置</el-button>
      </div>
      <el-table :data="tableData" stripe>
        <el-table-column type="expand">
          <template slot-scope="scope">
            <div style="padding: 10px 20px; background: #f5f7fa; border-radius: 4px">
              <div v-if="scope.row.replies && scope.row.replies.length > 0">
                <div v-for="reply in scope.row.replies" :key="reply.id" style="margin-bottom: 10px">
                  <div style="display: flex; align-items: center; margin-bottom: 5px">
                    <span style="font-weight: bold; margin-right: 5px">{{ reply.userName }}</span>
                    <el-tag size="mini" :type="reply.userRole === 'ADMIN' ? 'danger' : 'primary'">{{ reply.userRole === 'ADMIN' ? '管理员' : '商家' }}</el-tag>
                    <span style="font-size: 12px; color: #999; margin-left: 10px">{{ formatTime(reply.time) }}</span>
                  </div>
                  <div style="margin-bottom: 5px">{{ reply.content }}</div>
                  <div style="margin-top: 5px">
                    <el-button size="mini" type="danger" @click="delReply(reply.id)">删除回复</el-button>
                  </div>
                </div>
              </div>
              <div v-else style="color: #999; padding: 10px;">
                暂无回复
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" align="center"></el-table-column>
        <el-table-column prop="content" label="评价内容" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="score" label="评分" width="100" align="center">
          <template slot-scope="scope">
            <el-rate v-model="scope.row.score" disabled show-score text-color="#ff9900"></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="userName" label="用户名"></el-table-column>
        <el-table-column prop="time" label="评价时间" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            {{ formatTime(scope.row.time) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button plain type="danger" size="mini" @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin: 10px 0">
        <el-pagination
            background
            layout="total, prev, pager, next"
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-size="pageSize"
            :total="total">
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "Comment",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      goodsName: '',
      userName: '',
      total: 0,
      user: JSON.parse(localStorage.getItem('user') || '{}'),
    }
  },
  created() {
    this.load()
  },
  methods: {
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/comment/page', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          goodsName: this.goodsName,
          userName: this.userName
        }
      }).then(res => {
        this.tableData = res.data?.records
        this.total = res.data?.total
      })
    },
    del(id) {
      this.$confirm('确认删除该评价吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/comment/' + id).then(res => {
          if (res.code === '200') {
            this.$notify.success({title: '成功', message: '删除成功', showClose: false, duration: 2000});
            this.load(1)
          } else {
            this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
          }
        })
      }).catch(() => {
      })
    },
    reset() {
      this.goodsName = ''
      this.userName = ''
      this.load()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.load()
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
    delReply(id) {
      this.$confirm('确认删除该回复吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/commentReply/' + id).then(res => {
          if (res.code === '200') {
            this.$notify.success({title: '成功', message: '删除成功', showClose: false, duration: 2000});
            this.load(1)
          } else {
            this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
          }
        })
      }).catch(() => {
      })
    }
  }
}
</script>

<style scoped>

</style>
