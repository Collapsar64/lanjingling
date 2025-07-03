<template>
  <div>
    <div class="tabs">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="待审批" name="pending"></el-tab-pane>
        <el-tab-pane label="已审批" name="approved"></el-tab-pane>
      </el-tabs>
    </div>
    <div class="search-bar" style="margin-bottom: 16px;">
      <el-input
          v-model="searchId"
          placeholder="请输入ID查询"
          style="width: 200px; margin-right: 8px;"
          @keyup.enter.native="searchById"
      ></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="searchById">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="clearSearch">重置</el-button>
    </div>


    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" align="center" width="80"></el-table-column>
        <el-table-column prop="firmName" label="企业名称" align="center"></el-table-column>
        <el-table-column prop="industry" label="行业" align="center"></el-table-column>
        <el-table-column label="营业执照" align="center">
          <template #default="scope">
            <img
                v-if="scope.row.businessLicense"
                :src="scope.row.businessLicense"
                alt="营业执照"
                style="width: 100px; height: auto; cursor: pointer"
                @click="handlePreview(scope.row.businessLicense)"
            />
            <span v-else>暂无</span>
          </template>
        </el-table-column>
        <el-table-column label="法人身份证正面" align="center">
          <template #default="scope">
            <img
                v-if="scope.row.frontIdCard"
                :src="scope.row.frontIdCard"
                alt="法人身份证正面"
                style="width: 100px; height: auto; cursor: pointer"
                @click="handlePreview(scope.row.frontIdCard)"
            />
            <span v-else>暂无</span>
          </template>
        </el-table-column>
        <el-table-column label="法人身份证背面" align="center">
          <template #default="scope">
            <img
                v-if="scope.row.backIdCard"
                :src="scope.row.backIdCard"
                alt="法人身份证背面"
                style="width: 100px; height: auto; cursor: pointer"
                @click="handlePreview(scope.row.backIdCard)"
            />
            <span v-else>暂无</span>
          </template>
        </el-table-column>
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
      searchId: ""
    }
  },
  created() {
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}');
    let accountId = user?.accountId || null;  // 根据你的localStorage结构，如果是 user.accountId 就写 user.accountId

    if (accountId) {
      this.$request.get(`/admin/getByAccountId?accountId=${accountId}`).then(res => {
        if (res.code === '200') {
          this.currentAdminId = res.data.adminId;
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
            this.$request.put(`/firmApplication/setStatus?id=${row.id}&status=PASSED&adminId=${this.currentAdminId}`)
                .then(res => {
                  if (res.code === '200') {
                    // 更新employer状态为treated
                    this.updateEmployerStatus(row.employerId, 'treated', row.id);

                    // 录入公司表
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
                    this.updateEmployerStatus(row.employerId, 'treated', null);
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
              this.updateEmployerStatus(row.employerId, 'untreated', null);
              this.$message.success("已改回待审批");
              this.load();
            } else {
              this.$message.error(res.msg);
            }
          });
    },
    searchById() {
      if (!this.searchId) {
        this.$message.warning("请输入ID");
        return;
      }
      this.$request.get(`/firmApplication/get/${this.searchId}`)
          .then(res => {
            if (res.code === '200') {
              this.tableData = res.data ? [res.data] : [];
              if (!res.data) {
                this.$message.info("未找到对应数据");
              }
            } else {
              this.$message.error(res.msg);
            }
          });
    },
    clearSearch() {
      this.searchId = "";
      this.load();  // 重新加载所有数据
    },
    updateEmployerStatus(employerId, status, firmId) {
      console.log("传入：",employerId,status,firmId);
      this.$request.put('/employer/update', {
        employerId: employerId,
        status: status.toUpperCase(),
        level: status === 'TREATED' ? 1 : 0,
        firmId: firmId,
      }).then(res => {
        if (res.code !== '200') {
          this.$message.error("更新申请人状态失败：" + res.msg);
        }
      });
    }
  }
}
</script>




<style scoped>
</style>
