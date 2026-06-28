<template>
  <div class="recording-detail" v-loading="loading">
    <div class="detail-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="$router.back()">返回</el-button>
      <h3 class="page-title">{{ recording.title }}</h3>
      <div class="header-actions">
        <el-tag :type="recording.isImportant?'danger':'info'" size="small" @click="toggleImp">
          <i :class="recording.isImportant?'el-icon-star-on':'el-icon-star-off'"></i> {{ recording.isImportant?'已标记重要':'标记重要' }}
        </el-tag>
        <span class="duration-label">时长: {{ fmtDur(recording.duration) }}</span>
        <span class="duration-label">上传: {{ recording.createTime }}</span>
      </div>
    </div>

    <div class="detail-body">
      <div class="main-panel">
        <el-card class="audio-card">
          <div slot="header"><span>录音播放</span></div>
          <audio v-if="audioUrl" :src="audioUrl" controls style="width:100%"></audio>
          <div v-else class="no-audio">音频加载中...</div>
        </el-card>

        <el-card class="transcription-card">
          <div slot="header"><span>语音转文字</span></div>
          <div v-if="recording.status===0" class="processing-tip">
            <i class="el-icon-loading"></i> 正在处理中，请稍候...
          </div>
          <div v-else-if="recording.status===2" class="error-tip">
            <i class="el-icon-warning"></i> {{ recording.contentSummary || '处理失败' }}
          </div>
          <div v-else class="transcription-list">
            <div v-for="(seg, idx) in transcriptionList" :key="idx" class="transcription-item">
              <div class="seg-header">
                <span class="seg-time">{{ seg.start }} - {{ seg.end }}</span>
                <span class="seg-speaker">{{ seg.speaker }}</span>
              </div>
              <div class="seg-text">{{ seg.text }}</div>
            </div>
            <div v-if="transcriptionList.length===0" class="empty-tip">暂无转写内容</div>
          </div>
        </el-card>
      </div>

      <div class="side-panel">
        <el-card class="summary-card">
          <div slot="header"><span>全文摘要总结</span></div>
          <div class="summary-content" v-html="formatText(recording.fullSummary) || '暂无内容'"></div>
        </el-card>

        <el-card class="speech-card">
          <div slot="header"><span>发言总结</span></div>
          <div class="summary-content" v-html="formatText(recording.speechSummary) || '暂无内容'"></div>
        </el-card>

        <el-card class="qa-card">
          <div slot="header"><span>问答回顾</span></div>
          <div class="summary-content" v-html="formatText(recording.qaReview) || '暂无内容'"></div>
        </el-card>

        <el-card class="mindmap-card">
          <div slot="header"><span>思维导图</span></div>
          <mind-map v-if="recording.mindMap && recording.mindMap !== '{}'" :data="recording.mindMap" />
          <div v-else class="empty-tip">暂无内容</div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
import { getRecording, toggleImportant } from '../api/recording'
import MindMap from '../components/MindMap.vue'
export default {
  name: 'RecordingDetail',
  components: { MindMap },
  data() { return { recording: {}, loading: false, pollTimer: null } },
  computed: {
    audioUrl() { return this.recording.filePath ? '/api/uploads/' + this.recording.filePath : '' },
    transcriptionList() {
      try {
        const raw = this.recording.transcription
        if (!raw) return []
        const parsed = JSON.parse(raw)
        if (Array.isArray(parsed)) return parsed
        return []
      } catch (e) { return [] }
    }
  },
  created() { this.loadData() },
  beforeDestroy() { if (this.pollTimer) clearInterval(this.pollTimer) },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getRecording(this.$route.params.id)
        this.recording = res.data
        if (this.recording.status === 0) this.startPolling()
      } catch (e) {} finally { this.loading = false }
    },
    startPolling() {
      this.pollTimer = setInterval(async () => {
        try {
          const res = await getRecording(this.$route.params.id)
          this.recording = res.data
          if (this.recording.status !== 0) clearInterval(this.pollTimer)
        } catch (e) { clearInterval(this.pollTimer) }
      }, 5000)
    },
    async toggleImp() { await toggleImportant(this.recording.id); this.recording.isImportant = this.recording.isImportant ? 0 : 1 },
    fmtDur(s) { if (!s) return '00:00'; return (Math.floor(s/60)<10?'0':'')+Math.floor(s/60)+':'+(s%60<10?'0':'')+s%60 },
    formatText(t) { return t ? t.replace(/\n/g, '<br>').replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>') : '' }
  }
}
</script>

<style scoped>
.detail-header { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; flex-wrap: wrap; }
.page-title { margin: 0; font-size: 20px; color: #303133; }
.header-actions { display: flex; align-items: center; gap: 12px; margin-left: auto; }
.duration-label { font-size: 13px; color: #909399; }
.detail-body { display: flex; gap: 20px; }
.main-panel { flex: 1; min-width: 0; }
.side-panel { width: 380px; flex-shrink: 0; display: flex; flex-direction: column; gap: 16px; }
.audio-card { margin-bottom: 16px; }
.transcription-item { padding: 12px 0; border-bottom: 1px solid #ebeef5; }
.transcription-item:last-child { border-bottom: none; }
.seg-header { display: flex; align-items: center; gap: 12px; margin-bottom: 6px; }
.seg-time { font-size: 12px; color: #909399; background: #f5f7fa; padding: 2px 8px; border-radius: 4px; }
.seg-speaker { font-size: 13px; color: #409EFF; font-weight: 600; }
.seg-text { font-size: 14px; color: #303133; line-height: 1.6; }
.processing-tip, .error-tip, .empty-tip, .no-audio { text-align: center; padding: 30px; color: #909399; font-size: 14px; }
.processing-tip i { font-size: 24px; color: #E6A23C; margin-right: 8px; }
.error-tip i { color: #F56C6C; margin-right: 8px; }
.summary-content { font-size: 14px; color: #606266; line-height: 1.8; white-space: pre-wrap; }
</style>
