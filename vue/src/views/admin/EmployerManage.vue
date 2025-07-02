<template>
  <div>
    <div class="search">
      <el-select v-model="searchType" placeholder="选择查询类型" style="width: 150px;">
        <el-option label="按loginId查询" value="loginId"></el-option>
        <el-option label="按firmId查询" value="firmId"></el-option>
      </el-select>
      <el-input
          placeholder="请输入查询值"
          style="width: 200px; margin-left: 10px;"
          v-model="searchValue"
          @keyup.enter="search"
      ></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="search">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="accountId" label="AccountId" align="center"></el-table-column>
        <el-table-column prop="employerId" label="EmployerId" align="center"></el-table-column>
        <el-table-column prop="loginId" label="LoginId" align="center"></el-table-column>
        <el-table-column prop="realName" label="姓名" align="center"></el-table-column>
        <el-table-column prop="firmId" label="firmId" align="center"></el-table-column>
        <el-table-column prop="firmName" label="公司名" align="center"></el-table-column>
        <el-table-column prop="position" label="职位" align="center"></el-table-column>
        <el-table-column prop="level" label="Level" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" align="center"></el-table-column>
        <el-table-column prop="position" label="职位" align="center"></el-table-column>
        <el-table-column prop="gender" label="性别" align="center"></el-table-column>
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
        title="编辑雇主信息"
        v-model="fromVisible"
        width="30%"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <el-form :model="form" label-width="100px" style="padding-right: 50px">
        <el-form-item label="Level">
          <el-select v-model="form.level" placeholder="请选择level">
            <el-option label="0" :value="0"></el-option>
            <el-option label="1" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="form.status" placeholder="请选择status">
            <el-option label="UNTREATED" value="UNTREATED"></el-option>
            <el-option label="TREATED" value="TREATED"></el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button type="warning" @click="resetPassword">重置密码为 000000</el-button>
        <el-button type="primary" @click="saveEdit">保 存</el-button>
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
      searchType: 'loginId', // 默认按loginId
      searchValue: '',       // 查询值
      fromVisible: false,
      form: {}
    }
  } ,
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
      this.$confirm(`确认将用户 [${this.form.realName}] 密码重置为 000000？`, "提示", {type: "warning"})
          .then(() => {
            this.$request.put(`/employer/updatePassword?loginId=${this.form.loginId}&password=000000`)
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
      let query = `pageNum=${this.pageNum}&pageSize=${this.pageSize}`;
      if (this.searchValue) {
        query += `&${this.searchType}=${this.searchValue}`;
      }
      this.$request.get(`/employer/page?${query}`)
          .then(res => {
            this.tableData = res.data?.list || [];
            this.total = res.data?.total || 0;
          });
    },
    reset() {
      this.searchValue = '';
      this.pageNum = 1;
      this.load();
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum;
      this.load();
    },
    saveEdit() {
      this.$request.put('/employer/update', this.form)
          .then(res => {
            if (res.code === '200') {
              this.$message.success("更新成功");
              this.fromVisible = false;
              this.load(); // 刷新表格
            } else {
              this.$message.error(res.msg);
            }
          })
    },
  }
}
</script>

<style scoped>
</style>
