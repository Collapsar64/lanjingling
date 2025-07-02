<template>
  <div>
    <div class="search">
      <el-input placeholder="请输入loginId查询" style="width: 200px" v-model="searchLoginId" @keyup.enter="search"></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="search">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="accountId" label="accountId" align="center"></el-table-column>
        <el-table-column prop="seekerId" label="seekerId" align="center"></el-table-column>
        <el-table-column prop="loginId" label="loginId" align="center"></el-table-column>
        <el-table-column prop="realName" label="姓名" align="center"></el-table-column>
        <el-table-column prop="age" label="年龄" align="center"></el-table-column>
        <el-table-column prop="gender" label="性别" align="center"></el-table-column>
        <el-table-column prop="role" label="角色" align="center"></el-table-column>
        <el-table-column prop="phone" label="电话" align="center"></el-table-column>
        <el-table-column prop="email" label="邮箱" align="center"></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" align="center"></el-table-column>
        <el-table-column prop="createdAt" label="创建时间" align="center"></el-table-column>
        <el-table-column label="操作" align="center" width="120">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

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
    </div>

    <el-dialog
        title="重置密码"
        v-model="fromVisible"
        width="30%"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <el-form :model="form" label-width="100px" style="padding-right: 50px">
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="姓名" disabled></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="电话" disabled></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱" disabled></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button type="warning" @click="resetPassword">重置密码为 000000</el-button>
        <el-button @click="fromVisible = false">取 消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "SeekerManage",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      searchLoginId: '',
      fromVisible: false,
      form: {}
    }
  },
  created() {
    this.load();
  },
  methods: {
    search() {
      this.pageNum = 1;
      this.load();
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row));
      this.fromVisible = true;
    },

    resetPassword() {
      console.log("用户：", this.form.loginId);
      this.$confirm(`确认将用户 [${this.form.realName}] 密码重置为 000000？`, "提示", {type: "warning"})
          .then(() => {
            this.$request.put(`/seeker/updatePassword?loginId=${this.form.loginId}&password=000000`)
                .then(res => {
                  if (res.code === '200') {
                    this.$message.success("密码已重置为 000000");
                    this.fromVisible = false;
                  } else {
                    this.$message.error(res.msg);
                  }
                });
          });
    },
    load() {
      console.log("<UNK>", this.searchLoginId);
      let query = `pageNum=${this.pageNum}&pageSize=${this.pageSize}`;
      if (this.searchLoginId) {
             query += `&loginId=${this.searchLoginId}`;
           }
      this.$request.get(`/seeker/page?${query}`, {
        loginId: this.searchLoginId
      }).then(res => {
        this.tableData = res.data?.list || [];
        this.total = res.data?.total || 0;
      });
    },
    reset() {
      this.searchLoginId = '';
      this.pageNum = 1;
      this.load();
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum;
      this.load();
    },
  }
}
</script>

<style scoped>
</style>
