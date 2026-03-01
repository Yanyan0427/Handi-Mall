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
                    <span style="font-size: 12px; color: #999; margin-left: 10px">{{ reply.time }}</span>
                  </div>
                  <div style="margin-bottom: 5px">{{ reply.content }}</div>
                  <div v-if="reply.userId === user.id" style="margin-top: 5px">
                    <el-button size="mini" type="primary" @click="showEditReplyDialog(reply)">修改</el-button>
                    <el-button size="mini" type="danger" @click="delReply(reply.id)">删除</el-button>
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
        <el-table-column prop="time" label="评价时间" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button plain type="primary" size="mini" @click="showReplyDialog(scope.row)">回复</el-button>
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

    <!-- 修改回复对话框 -->
    <el-dialog title="修改回复" :visible.sync="editReplyDialogVisible" width="40%">
      <el-form :model="editReplyForm">
        <el-form-item>
          <el-input type="textarea" v-model="editReplyForm.content" :rows="4" placeholder="请输入回复内容"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editReplyDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitEditReply">确 定</el-button>
      </span>
    </el-dialog>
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
      replyDialogVisible: false,
      replyForm: {
        commentId: null,
        content: ''
      },
      currentComment: null,
      editReplyDialogVisible: false,
      editReplyForm: {
        id: null,
        content: ''
      }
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
    reset() {
      this.goodsName = ''
      this.userName = ''
      this.load()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.load()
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
          this.load()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    showEditReplyDialog(reply) {
      this.editReplyForm = {
        id: reply.id,
        content: reply.content
      }
      this.editReplyDialogVisible = true
    },
    submitEditReply() {
      if (!this.editReplyForm.content) {
        this.$message.warning('请输入回复内容')
        return
      }

      this.$request.put('/commentReply/update', this.editReplyForm).then(res => {
        if (res.code === '200') {
          this.$message.success('修改成功')
          this.editReplyDialogVisible = false
          this.load()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    delReply(id) {
      this.$confirm('确认删除该回复吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/commentReply/' + id).then(res => {
          if (res.code === '200') {
            this.$notify.success({title: '成功', message: '删除成功', showClose: false, duration: 2000});
            this.load()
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
