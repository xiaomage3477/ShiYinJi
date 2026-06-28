<template>
  <div class="dashboard">
    <h3 class="page-title">控制台</h3>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#409EFF"><i class="el-icon-headset"></i></div>
          <div class="stat-info"><div class="stat-num">{{ stats.total }}</div><div class="stat-label">总录音数</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#67C23A"><i class="el-icon-check"></i></div>
          <div class="stat-info"><div class="stat-num">{{ stats.completed }}</div><div class="stat-label">已处理</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#E6A23C"><i class="el-icon-loading"></i></div>
          <div class="stat-info"><div class="stat-num">{{ stats.processing }}</div><div class="stat-label">处理中</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#F56C6C"><i class="el-icon-star-off"></i></div>
          <div class="stat-info"><div class="stat-num">{{ stats.important }}</div><div class="stat-label">重要标记</div></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="recent-card">
      <div slot="header"><span>近期录音</span></div>
      <el-table :data="recordings" style="width:100%" @row-click="goDetail" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="contentSummary" label="内容概要" min-width="250" show-overflow-tooltip>
          <template slot-scope="{ row }">
            <span v-if="row.status === 0" style="color:#E6A23C">处理中...</span>
            <span v-else-if="row.status === 2" style="color:#F56C6C">处理失败</span>
            <span v-else>{{ row.contentSummary || '暂无概要' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="时长" width="100">
          <template slot-scope="{ row }">{{ formatDuration(row.duration) }}</template>
        </el-table-column>
        <el-table-column label="上传时间" width="170">
          <template slot-scope="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row.status===1?'success':row.status===2?'danger':'warning'" size="small">
              {{ row.status===1?'已完成':row.status===2?'失败':'处理中' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getRecordings } from '../api/recording'
export default {
  name: 'Dashboard',
  data() { return { recordings: [], stats: { total: 0, completed: 0, processing: 0, important: 0 }, loading: false } },
  created() { this.loadData() },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getRecordings({ page: 1, size: 5 })
        this.recordings = res.data.records || []
        const allRes = await getRecordings({ page: 1, size: 1000 })
        const all = allRes.data.records || []
        this.stats.total = allRes.data.total || 0
        this.stats.completed = all.filter(r => r.status === 1).length
        this.stats.processing = all.filter(r => r.status === 0).length
        this.stats.important = all.filter(r => r.isImportant === 1).length
      } catch (e) {} finally { this.loading = false }
    },
    goDetail(row) { this.$router.push('/recording/' + row.id) },
    formatDuration(s) { if (!s) return '00:00'; const m = Math.floor(s/60); const sec = s%60; return (m<10?'0':'')+m+':'+(sec<10?'0':'')+sec },
    formatTime(t) { return t || '' }
  }
}
</script>

<style scoped>
.page-title { margin: 0 0 20px; font-size: 20px; color: #303133; }
.stats-row { margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; padding: 0; }
.stat-card >>> .el-card__body { display: flex; align-items: center; width: 100%; }
.stat-icon { width: 60px; height: 60px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 28px; margin-right: 16px; flex-shrink: 0; }
.stat-info { flex: 1; }
.stat-num { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.recent-card { margin-top: 10px; }
.recent-card .el-table { cursor: pointer; }
</style>
