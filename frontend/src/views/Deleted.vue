<template>
  <div>
    <h3 class="page-title">最近删除</h3>
    <el-table :data="recordings" style="width:100%" v-loading="loading">
      <el-table-column type="index" width="50" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="contentSummary" label="内容概要" min-width="280" show-overflow-tooltip />
      <el-table-column label="删除时间" width="170"><template slot-scope="{ row }">{{ row.deletedTime }}</template></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" icon="el-icon-refresh-left" @click="restore(row)">恢复</el-button>
          <el-button type="text" icon="el-icon-delete" style="color:#F56C6C" @click="permanentDelete(row)">彻底删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-if="total>0" layout="total, prev, pager, next" :total="total" :page-size="20" :current-page.sync="page" @current-change="loadData" style="margin-top:16px;text-align:right" />
  </div>
</template>
<script>
import { getRecordings, deleteRecording, restoreRecording } from '../api/recording'
export default {
  name: 'Deleted',
  data() { return { recordings: [], total: 0, page: 1, loading: false } },
  created() { this.loadData() },
  methods: {
    async loadData() { this.loading = true; try { const r = await getRecordings({ page: this.page, size: 20, deleted: 1 }); this.recordings = r.data.records||[]; this.total = r.data.total||0 } catch(e){} finally { this.loading = false } },
    async restore(row) { await restoreRecording(row.id); this.$message.success('已恢复'); this.loadData() },
    async permanentDelete(row) { await this.$confirm('彻底删除不可恢复?'); await deleteRecording(row.id); this.$message.success('已彻底删除'); this.loadData() }
  }
}
</script>
<style scoped>.page-title { margin: 0 0 16px; font-size: 20px; color: #303133; }</style>
