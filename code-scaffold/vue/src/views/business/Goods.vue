<template>
  <div class="goods-container">
    <div class="header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="handleAdd">新增商品</el-button>
    </div>

    <div class="search-section">
      <el-input v-model="name" placeholder="请输入商品名称" style="width: 200px" clearable></el-input>
      <el-button type="primary" @click="load" icon="el-icon-search">搜索</el-button>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="商品名称"></el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="store" label="库存" width="100"></el-table-column>
      <el-table-column prop="sales" label="销量" width="100"></el-table-column>
      <el-table-column prop="state" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.state === '上架' ? 'success' : 'info'">
            {{ scope.row.state }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="date" label="创建时间" width="180"></el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button 
            size="mini" 
            :type="scope.row.state === '上架' ? 'warning' : 'success'"
            @click="handleToggleState(scope.row)">
            {{ scope.row.state === '上架' ? '下架' : '上架' }}
          </el-button>
          <el-popconfirm
            title="确定删除吗？"
            @confirm="handleDelete(scope.row.id)"
          >
            <el-button size="mini" type="danger" slot="reference">删除</el-button>
          </el-popconfirm>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="50%">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品描述" prop="descr">
          <el-input v-model="form.descr" placeholder="请输入商品描述"></el-input>
        </el-form-item>
        <el-form-item label="商品详情" prop="content">
          <el-input type="textarea" v-model="form.content" placeholder="请输入商品详情"></el-input>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="商品库存" prop="store">
          <el-input-number v-model="form.store" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="商品分类" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="item in typeOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品封面" prop="cover">
          <el-upload
            class="avatar-uploader"
            action="http://localhost:9999/files/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess">
            <img v-if="form.cover" :src="form.cover" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="商品状态" prop="state">
          <el-select v-model="form.state" placeholder="请选择状态" style="width: 100%">
            <el-option label="上架" value="上架"></el-option>
            <el-option label="下架" value="下架"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'BusinessGoods',
  data() {
    return {
      tableData: [],
      name: '',
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '',
      form: {},
      rules: {
        name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
        price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
        store: [{ required: true, message: '请输入商品库存', trigger: 'blur' }],
        typeId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
        state: [{ required: true, message: '请选择商品状态', trigger: 'change' }]
      },
      typeOptions: []
    }
  },
  mounted() {
    this.load()
    this.loadTypes()
  },
  methods: {
    load() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      this.$request.get('/goods/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          name: this.name,
          userId: user.id
        }
      }).then(res => {
        if (res.code === '200') {
          this.tableData = res.data.records
          this.total = res.data.total
        }
      })
    },
    loadTypes() {
      this.$request.get('/type/selectAll').then(res => {
        if (res.code === '200') {
          this.typeOptions = res.data
        }
      })
    },
    handleAdd() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      this.dialogTitle = '新增商品'
      this.form = {
        userId: user.id,
        state: '上架'
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑商品'
      this.form = JSON.parse(JSON.stringify(row))
      this.dialogVisible = true
    },
    handleToggleState(row) {
      const newState = row.state === '上架' ? '下架' : '上架'
      this.$confirm(`确定要${newState}该商品吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$request.put('/goods/update', {
          ...row,
          state: newState
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    handleDelete(id) {
      this.$request.delete('/goods/delete', {
        params: { id }
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('删除成功')
          this.load()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          const url = this.form.id ? '/goods/update' : '/goods/add'
          this.$request.post(url, this.form).then(res => {
            if (res.code === '200') {
              this.$message.success('保存成功')
              this.dialogVisible = false
              this.load()
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    },
    handleAvatarSuccess(res) {
      this.form.cover = res.data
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
.goods-container {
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

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>
