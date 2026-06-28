<template>
  <div>
    <h3 class="page-title">重要标记</h3>
    <el-table :data="recordings" style="width:100%" v-loading="loading" @row-click="goDetail">
      <el-table-column type="index" width="50" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="contentSummary" label="内容概要" min-width="280" show-overflow-tooltip />
      <el-table-column label="时长" width="100"><template slot-scope="{ row }">{{ fmtDur(row.duration) }}</template></el-table-column>
      <el-table-column label="上传时间" width="170"><template slot-scope="{ row }">{{ row.createTime }}</template></el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" icon="el-icon-star-on" @click.stop="unmark(row)" />
          <el-button type="text" icon="el-icon-view" @click.stop="goDetail(row)" />
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-if="total>0" layout="total, prev, pager, next" :total="total" :page-size="20" :current-page.sync="page" @current-change="loadData" style="margin-top:16px;text-align:right" />
  </div>
</template>
<script>
import { getRecordings, toggleImportant } from '../api/recording'
export default {
  name: 'Important',
  data() { return { recordings: [], total: 0, page: 1, loading: false } },
  created() { this.loadData() },
  methods: {
    async loadData() { this.loading = true; try { const r = await getRecordings({ page: this.page, size: 20, important: 1 }); this.recordings = r.data.records||[]; this.total = r.data.total||0 } catch(e){} finally { this.loading = false } },
    async unmark(row) { await toggleImportant(row.id); this.loadData() },
    goDetail(row) { this.$router.push('/recording/' + row.id) },
    fmtDur(s) { if(!s) return '00:00'; return (Math.floor(s/60)<10?'0':'')+Math.floor(s/60)+':'+(s%60<10?'0':'')+s%60 }
  }
}
</script>
<style scoped>.page-title { margin: 0 0 16px; font-size: 20px; color: #303133; }</style>
