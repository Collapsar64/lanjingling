<template>
  <div>
    <!-- 第一个表格：已处理列表 -->
    <h3>已处理申请</h3>
    <div style="margin-right: 5px">
      <el-input placeholder="请输入id查询" style="width: 200px; margin-right: 10px" v-model="searchedEmployerId"></el-input>
      <el-input placeholder="请输入姓名查询" style="width: 200px" v-model="searchedRealName"></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="loadData">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>
    <div class="table-section">
      <el-table :data="approvedData" strip @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="employerId" label="id" width="70"></el-table-column>
        <el-table-column prop="realName" label="姓名"></el-table-column>
        <el-table-column label="头像">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-image style="width: 40px; height: 40px; border-radius: 50%"
                        v-if="scope.row.avatarUrl"
                        :src="scope.row.avatarUrl"
                        :preview-src-list="[scope.row.avatarUrl]"></el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别"></el-table-column>
        <el-table-column prop="phone" label="电话"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
        <el-table-column prop="dealTime" label="处理时间"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template v-slot="scope">
            {{ statusMap[scope.row.status] || scope.row.status }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="180">
          <template v-slot="scope">
            <el-button size="mini" type="danger" plain
                       @click="approve(scope.row.employerId, 'UNTREATED')">取消操作</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination">
      <el-pagination
          background
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total">
      </el-pagination>
    </div>
    <div class="el-card" style="background-color: gray; height: 5px; margin-bottom: 20px"></div>
    <!-- 第二个表格：待处理列表 -->
    <div class="table-section">
      <div style="display: flex; align-items: flex-end">
        <h3 style="flex: 1">待处理申请</h3>
        <p style="color: #666666; margin-right: 5px">剩余{{leftWorkNum}}项待处理</p>
        <el-button type="primary" size="default" style="margin-right: 25px" @click="workAdd">增加</el-button>
      </div>

      <el-table :data="pendingData" strip @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="employerId" label="序号" width="70"></el-table-column>
        <el-table-column prop="realName" label="姓名"></el-table-column>
        <el-table-column label="头像">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-image style="width: 40px; height: 40px; border-radius: 50%"
                        v-if="scope.row.avatarUrl"
                        :src="scope.row.avatarUrl"
                        :preview-src-list="[scope.row.avatarUrl]"></el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别"></el-table-column>
        <el-table-column prop="phone" label="电话"></el-table-column>
        <el-table-column prop="email" label="邮箱"></el-table-column>
        <el-table-column label="操作" align="center" width="180">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain
                       @click="approve(scope.row.employerId, 'TREATED')">批准</el-button>
            <el-button size="mini" type="warning" plain
                       @click="approve(scope.row.employerId, 'REJECTED')">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页和搜索 -->



  </div>
</template>

<script>
export default {
  name: "ApprovalManagement",
  data() {
    return {
      approvedData: [],  // 已批准数据
      pendingData: [],    // 待处理数据
      pageNum: 1,
      pageSize: 5,
      total: 0,
      searchedRealName: null,
      searchedEmployerId: null,
      leftWorkNum: 0,
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      levelOptions: [
        { value: 0, label: '高级管理者' },
        { value: 1, label: '招聘员工' }
      ]
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    // 加载数据
    loadData() {
      this.loadApprovedData();
      this.loadPendingData();
    },

    // 加载已批准数据
    loadApprovedData() {
      this.$request.get('/employer/approvedList', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          opId: this.user.employerId,
          employerId: this.searchedEmployerId,
          realName: this.searchedRealName
        }
      }).then(res => {
        this.approvedData = res.data?.list || [];
        this.total = res.data?.total
      });
    },

    // 加载待处理数据
    loadPendingData() {
      this.$request.get('/employer/page', {
        params: {
          pageNum: 1,
          pageSize: 100,
          opId: this.user.employerId,
          status: 'UNTREATED'
        }
      }).then(res => {
        this.pendingData = res.data?.list || [];
        this.leftWorkNum = res.data.size
      });
    },

    // 批准申请
    approve(employerId, status) {
      let str = '撤销'
      if(status === 'TREATED')
        str = '批准'
      else if(status === 'REJECTED')
        str = '拒绝'
      this.$confirm(`确定${str}申请吗?`, '提示', { type: 'warning' }).then(() => {
        this.$request.put(`/employer/approve/${employerId}`, null, {
          params: { status: status }
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('更改成功');
            this.loadData();
          } else {
            this.$message.error(res.msg);
          }
        });
      });
    },

    // 其他方法...
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum;
      this.loadData();
    },

    reset() {
      this.searchedEmployerId = null;
      this.searchedRealName = null;
      this.loadData();
    },

    workAdd() {
      this.$request.put(`/employer/work/add`, null, {
        params: {
          opId: this.user.employerId,
          num: 5
        }
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('增加成功');
          this.loadData();
        } else {
          this.$message.error(res.msg);
        }
      });
    }
  },
  computed: {
    statusMap() {
      return {
        'UNTREATED': '未处理',
        'TREATED': '通过',
        'REJECTED': '拒绝'
      }
    }
  }
}
</script>

<style scoped>
.table-section {
  margin-bottom: 20px;
}
.table-section h3 {
  margin-bottom: 10px;
  color: #333;
}
</style>