<template>
  <div>
    <div class="search">
      <el-input
          placeholder="请输入公司名称查询"
          style="width: 200px"
          v-model="searchFirmName"
          @keyup.enter="search"
      ></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="search">查询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="firmId" label="公司ID" align="center"></el-table-column>
        <el-table-column prop="firmName" label="公司名称" align="center"></el-table-column>
        <el-table-column prop="logoUrl" label="Logo" align="center">
          <template v-slot="scope">
            <img :src="scope.row.logoUrl" alt="" style="width: 50px; height: 50px;" v-if="scope.row.logoUrl" />
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" align="center"></el-table-column>
        <el-table-column prop="address" label="地址" align="center"></el-table-column>
        <el-table-column prop="phone" label="电话" align="center"></el-table-column>
        <el-table-column prop="industry" label="行业" align="center"></el-table-column>
        <el-table-column prop="introduction" label="介绍" align="center"></el-table-column>
        <el-table-column label="操作" align="center" width="120">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
        title="编辑公司信息"
        v-model="formVisible"
        width="40%"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <el-form :model="form" label-width="100px" style="padding-right: 50px">
        <el-form-item label="公司名称">
          <el-input v-model="form.firmName" placeholder="公司名称"></el-input>
        </el-form-item>
        <el-form-item label="Logo URL">
          <el-input v-model="form.logoUrl" placeholder="logo url"></el-input>
        </el-form-item>
        <el-form-item label="类型">
          <el-input v-model="form.type" placeholder="公司类型"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="地址"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="电话"></el-input>
        </el-form-item>
        <el-form-item label="行业">
          <el-input v-model="form.industry" placeholder="行业"></el-input>
        </el-form-item>
        <el-form-item label="介绍">
          <el-input type="textarea" v-model="form.introduction" placeholder="公司介绍"></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button type="danger" @click="deleteFirm">删除</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
        <el-button @click="formVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "FirmManage",
  data() {
    return {
      tableData: [],
      searchFirmName: '',
      formVisible: false,
      form: {}
    }
  },
  created() {
    this.load();
  },
  methods: {
    load() {
      this.$request.get('/firm/listAll').then(res => {
        let data = res.data || [];
        if (this.searchFirmName) {
          // 前端模糊过滤
          data = data.filter(item => item.firmName?.includes(this.searchFirmName));
        }
        this.tableData = data;
      });
    },
    search() {
      this.load();
    },
    reset() {
      this.searchFirmName = '';
      this.load();
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row));
      this.formVisible = true;
    },
    deleteFirm() {
      this.$confirm(`确定要删除公司 [${this.form.firmName}] 吗？删除后无法恢复！`, '提示', {type: 'warning'})
          .then(() => {
            this.$request.delete(`/firm/delete?firmId=${this.form.firmId}`)
                .then(res => {
                  if (res.code === '200') {
                    this.$message.success("删除成功");
                    this.formVisible = false;
                    this.load();
                  } else {
                    this.$message.error(res.msg);
                  }
                })
          })
    },
    saveEdit() {
      this.$request.put('/firm/update', this.form).then(res => {
        if (res.code === '200') {
          this.$message.success("更新成功");
          this.formVisible = false;
          this.load();
        } else {
          this.$message.error(res.msg);
        }
      })
    }
  }
}
</script>
