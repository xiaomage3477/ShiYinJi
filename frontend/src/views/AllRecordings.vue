<template>
  <div>
    <div class="page-header">
      <h3 class="page-title">{{ folderId ? '文件夹录音' : '所有录音' }}</h3>
      <div class="page-actions">
        <el-input v-model="keyword" placeholder="搜索录音..." prefix-icon="el-icon-search" size="small" clearable style="width:220px;margin-right:10px" @clear="loadData" @keyup.enter.native="loadData" />
        <el-select v-model="statusFilter" placeholder="状态筛选" size="small" clearable style="width:120px" @change="loadData">
          <el-option label="已完成" :value="1" /><el-option label="处理中" :value="0" /><el-option label="失败" :value="2" />
        </el-select>
      </div>
    </div>
    <el-table :data="recordings" style="width:100%" v-loading="loading" @row-click="goDetail">
      <el-table-column type="index" width="50" />
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="contentSummary" label="内容概要" min-width="250" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span v-if="row.status===0" style="color:#E6A23C">处理中...</span>
          <span v-else-if="row.status===2" style="color:#F56C6C">处理失败</span>
          <span v-else>{{ row.contentSummary || '暂无' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="时长" width="100">
        <template slot-scope="{ row }">{{ fmtDur(row.duration) }}</template>
      </el-table-column>
      <el-table-column label="上传时间" width="170">
        <template slot-scope="{ row }">{{ row.createTime }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="row.status===1?'success':row.status===2?'danger':'warning'" size="small">{{ row.status===1?'已完成':row.status===2?'失败':'处理中' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" :icon="row.isImportant?'el-icon-star-on':'el-icon-star-off'" @click.stop="markImportant(row)" />
          <el-button type="text" icon="el-icon-folder-add" @click.stop="showMoveDialog(row)" />
          <el-button type="text" icon="el-icon-view" @click.stop="goDetail(row)" />
          <el-button type="text" icon="el-icon-delete" style="color:#F56C6C" @click.stop="handleDelete(row)" />
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-if="total>0" layout="total, prev, pager, next" :total="total" :page-size="pageSize" :current-page.sync="page" @current-change="loadData" style="margin-top:16px;text-align:right" />

    <el-dialog title="移动到文件夹" :visible.sync="moveVisible" width="400px">
      <el-select v-model="targetFolder" placeholder="选择文件夹" style="width:100%">
        <el-option v-for="f in folders" :key="f.id" :label="f.name" :value="f.id" />
      </el-select>
      <div slot="footer">
        <el-button @click="moveVisible=false">取消</el-button>
        <el-button type="primary" @click="confirmMove">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getRecordings, deleteRecording, toggleImportant, moveToFolder } from '../api/recording'
import { getFolders } from '../api/folder'
export default {
  name: 'AllRecordings',
  data() { return { recordings: [], total: 0, page: 1, pageSize: 20, loading: false, keyword: '', statusFilter: null, moveVisible: false, targetFolder: null, currentRow: null, folders: [] } },
  computed: { folderId() { return this.$route.params.id ? Number(this.$route.params.id) : null } },
  watch: { '$route.params.id'() { this.page = 1; this.loadData() } },
  created() { this.loadData(); this.loadFolders() },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = { page: this.page, size: this.pageSize }
        if (this.folderId) params.folderId = this.folderId
        if (this.statusFilter !== null) params.status = this.statusFilter
        const res = await getRecordings(params)
        this.recordings = res.data.records || []
        this.total = res.data.total || 0
      } catch (e) {} finally { this.loading = false }
    },
    async loadFolders() { const res = await getFolders(); this.folders = res.data || [] },
    async markImportant(row) { await toggleImportant(row.id); row.isImportant = row.isImportant ? 0 : 1 },
    async handleDelete(row) { await this.$confirm('确定删除?'); await deleteRecording(row.id); this.$message.success('已删除'); this.loadData() },
    showMoveDialog(row) { this.currentRow = row; this.targetFolder = null; this.moveVisible = true },
    async confirmMove() { if (!this.targetFolder) return; await moveToFolder(this.currentRow.id, this.targetFolder); this.moveVisible = false; this.$message.success('已移动'); this.loadData() },
    goDetail(row) { this.$router.push('/recording/' + row.id) },
    fmtDur(s) { if (!s) return '00:00'; return (Math.floor(s/60)<10?'0':'')+Math.floor(s/60)+':'+(s%60<10?'0':'')+s%60 }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { margin: 0; font-size: 20px; color: #303133; }
.page-actions { display: flex; align-items: center; }
</style>
