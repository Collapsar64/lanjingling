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
        <el-table-column prop="adminId" label="最后操作员ID" align="center"></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" align="center"></el-table-column>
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
      activeTab: "pending",
      tableData: [],
      currentAdminId: null,
    }
  },
  created() {
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}');
    console.log("本地用户：", user);
    let accountId = user?.accountId || null;  // 根据你的localStorage结构，如果是 user.accountId 就写 user.accountId
    console.log("accountId:", accountId);

    if (accountId) {
      this.$request.get(`/admin/getByAccountId?accountId=${accountId}`).then(res => {
        if (res.code === '200') {
          this.currentAdminId = res.data.adminId;
          console.log("获取到adminId:", this.currentAdminId);
        } else {
          this.$message.error("获取管理员信息失败：" + res.msg);
        }
      }).finally(() => {
        this.load();
      });
    } else {
      this.$message.error("未找到登录用户，请重新登录");
      this.load();  // 即使未登录也加载表格
    }
  },
  methods: {
    handleTabChange(tab) {
      this.load(tab.paneName);
    },
    load(tabName) {
      let active = tabName || this.activeTab;
      let statuses = active === 'pending' ? ['SENT'] : ['PASSED', 'REJECTED'];
      this.$request.get(`/firmApplication/list`).then(res => {
        if (res.code === '200') {
          this.tableData = res.data.filter(item => statuses.includes(item.status?.trim()));
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    approve(row) {
      this.$confirm(`确定通过企业 [${row.firmName}] 的申请吗？`, "提示", {type: "warning"})
          .then(() => {
            console.log("<传入的管理员id",this.currentAdminId);
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=PASSED&adminId=${this.currentAdminId}`)
                .then(res => {
                  if (res.code === '200') {
                    this.$request.post('/firm/add', {
                      firmId: row.id,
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
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=REJECTED&adminId=${this.currentAdminId}`)
                .then(res => {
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
      let msg = `确定将企业 [${row.firmName}] 申请状态改回待审批吗？`;
      if (row.status === 'PASSED') {
        msg += "\n注意：这将删除企业中现有的记录！";
      }
      this.$confirm(msg, "提示", {type: "warning"})
          .then(() => {
            if (row.status === 'PASSED') {
              this.$request.delete(`/firm/delete?firmId=${row.id}`).then(delRes => {
                if (delRes.code === '200') {
                  this.doSetStatusBack(row);
                } else {
                  this.$message.error("删除企业记录失败：" + delRes.msg);
                }
              });
            } else {
              this.doSetStatusBack(row);
            }
          });
    },
    doSetStatusBack(row) {
      this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=SENT&adminId=${this.currentAdminId}`)
          .then(res => {
            if (res.code === '200') {
              this.$message.success("已改回待审批");
              this.load();
            } else {
              this.$message.error(res.msg);
            }
          });
    }
  }
}
</script>




<style scoped>
</style>
