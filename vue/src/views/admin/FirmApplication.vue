<template>
  <div>
    <div class="tabs">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="待审批" name="pending"></el-tab-pane>
        <el-tab-pane label="已审批" name="approved"></el-tab-pane>
      </el-tabs>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" align="center" width="80"></el-table-column>
        <el-table-column prop="firmName" label="企业名称" align="center"></el-table-column>
        <el-table-column prop="industry" label="行业" align="center"></el-table-column>
        <el-table-column prop="code" label="信用代码" align="center"></el-table-column>
        <el-table-column prop="status" label="状态" align="center"></el-table-column>
        <el-table-column prop="employerId" label="申请人ID" align="center"></el-table-column>
        <el-table-column label="操作" align="center" width="220">
          <template v-slot="scope">
            <div v-if="activeTab === 'pending'">
              <el-button size="mini" type="success" plain @click="approve(scope.row)">通过</el-button>
              <el-button size="mini" type="danger" plain @click="reject(scope.row)">拒绝</el-button>
            </div>
            <div v-else>
              <el-button size="mini" type="warning" plain @click="backToPending(scope.row)">改回待审批</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
export default {
  name: "FirmApplicationManage",
  data() {
    return {
      activeTab: "pending",  // pending | approved
      tableData: [],
    }
  },
  created() {
    this.load();
  },
  methods: {
    handleTabChange() {
      this.load();
    },
    load() {
      let statuses = this.activeTab === 'pending' ? ['SENT'] : ['PASSED', 'REJECTED'];
      this.$request.get(`/firmApplication/list`).then(res => {
        if (res.code === '200') {
          // 前端过滤状态
          this.tableData = res.data.filter(item => statuses.includes(item.status));
        } else {
          this.$message.error(res.msg);
        }
        console.log("???",res);
      });
    },
    approve(row) {
      this.$confirm(`确定通过企业 [${row.firmName}] 的申请吗？`, "提示", {type: "warning"})
          .then(() => {
            // 先更新firm_application表的状态
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=PASSED`).then(res => {
              if (res.code === '200') {
                // 再添加到firm表
                this.$request.post('/firm/add', {
                  firmName: row.firmName,
                  industry: row.industry
                }).then(addRes => {
                  if (addRes.code === '200') {
                    this.$message.success("已通过申请并录入公司表");
                    this.load();
                  } else {
                    this.$message.error("录入公司表失败：" + addRes.msg);
                  }
                });
              } else {
                this.$message.error("审批失败：" + res.msg);
              }
            });
          });
    },
    reject(row) {
      this.$confirm(`确定拒绝企业 [${row.firmName}] 的申请吗？`, "提示", {type: "warning"})
          .then(() => {
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=REJECTED`).then(res => {
              if (res.code === '200') {
                this.$message.success("已拒绝");
                this.load();
              } else {
                this.$message.error(res.msg);
              }
            });
          });
    },
    backToPending(row) {
      this.$confirm(`确定将企业 [${row.firmName}] 申请状态改回待审批吗？`, "提示", {type: "warning"})
          .then(() => {
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=SENT`).then(res => {
              if (res.code === '200') {
                this.$message.success("已改回待审批");
                this.load();
              } else {
                this.$message.error(res.msg);
              }
            });
          });
    }
  }
}
</script>

<style scoped>
</style>
