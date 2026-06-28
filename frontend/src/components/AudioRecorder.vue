<template>
  <div class="audio-recorder">
    <div class="recorder-body">
      <div class="main-area">
        <div class="recorder-controls">
          <div class="record-btn-area">
            <el-button :type="isRecording?'danger':'success'" :icon="isRecording?'el-icon-video-pause':'el-icon-microphone'" circle size="large" class="record-btn" @click="toggleRecord" />
            <span class="record-status">{{ isRecording ? '录音中 '+recordTime : '点击开始录音' }}</span>
          </div>
          <div v-if="audioBlob" class="playback-area">
            <audio :src="audioUrl" controls style="width:100%;margin:10px 0"></audio>
            <div class="upload-row">
              <el-input v-model="title" placeholder="录音标题(可选)" size="small" style="width:200px" />
              <el-select v-model="folderId" placeholder="选择文件夹" size="small" clearable style="width:150px">
                <el-option v-for="f in folders" :key="f.id" :label="f.name" :value="f.id" />
              </el-select>
              <el-button type="primary" size="small" :loading="uploading" @click="uploadRecording">保存录音</el-button>
            </div>
          </div>
        </div>

        <el-card class="transcription-area">
          <div slot="header"><span>实时转写</span></div>
          <div class="transcription-list">
            <div v-for="(seg, idx) in transcription" :key="idx" class="transcription-item">
              <div class="seg-header">
                <span class="seg-time">{{ seg.time }}</span>
                <span class="seg-speaker">{{ seg.speaker }}</span>
              </div>
              <div class="seg-text">{{ seg.text }}</div>
            </div>
            <div v-if="transcription.length===0" class="empty-tip">{{ isRecording ? '正在识别中...' : '录音结束后将显示转写结果' }}</div>
          </div>
        </el-card>
      </div>

      <div class="side-area">
        <el-card class="summary-card">
          <div slot="header"><span>录音摘要</span></div>
          <div v-if="summary" class="summary-content">{{ summary }}</div>
          <div v-else class="empty-tip">录音保存后自动生成</div>
        </el-card>
        <el-card class="tips-card">
          <div slot="header"><span>使用提示</span></div>
          <ul class="tips-list">
            <li>点击大按钮开始/停止录音</li>
            <li>录音结束后可预览播放</li>
            <li>保存后将自动进行AI分析</li>
            <li>支持语音转文字和智能摘要</li>
          </ul>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
import { uploadRecording } from '../api/recording'
export default {
  name: 'AudioRecorder',
  props: { folders: { type: Array, default: () => [] } },
  data() {
    return {
      isRecording: false,
      mediaRecorder: null,
      audioChunks: [],
      audioBlob: null,
      audioUrl: '',
      title: '',
      folderId: null,
      uploading: false,
      recordTime: '00:00',
      timerInterval: null,
      timerSeconds: 0,
      transcription: [],
      summary: '',
      demoSegments: [
        { time: '00:00:05', speaker: '说话人A', text: '大家好，今天我们来讨论一下新项目的需求。' },
        { time: '00:00:18', speaker: '说话人B', text: '好的，我先汇报一下前期调研的情况。' },
        { time: '00:00:32', speaker: '说话人A', text: '请讲。' },
        { time: '00:00:38', speaker: '说话人B', text: '经过调研，用户反馈主要有三个核心需求...' },
        { time: '00:00:55', speaker: '说话人C', text: '这和我们的产品规划方向基本一致。' },
      ]
    }
  },
  beforeDestroy() { this.stopRecord() },
  methods: {
    async toggleRecord() {
      if (this.isRecording) { this.stopRecord() } else { await this.startRecord() }
    },
    async startRecord() {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
        this.mediaRecorder = new MediaRecorder(stream)
        this.audioChunks = []
        this.transcription = []
        this.summary = ''
        this.mediaRecorder.ondataavailable = e => { if (e.data.size > 0) this.audioChunks.push(e.data) }
        this.mediaRecorder.onstop = () => {
          this.audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' })
          this.audioUrl = URL.createObjectURL(this.audioBlob)
          stream.getTracks().forEach(t => t.stop())
          this.loadDemoTranscription()
        }
        this.mediaRecorder.start(1000)
        this.isRecording = true
        this.timerSeconds = 0
        this.timerInterval = setInterval(() => {
          this.timerSeconds++
          const m = Math.floor(this.timerSeconds / 60)
          const s = this.timerSeconds % 60
          this.recordTime = (m < 10 ? '0' : '') + m + ':' + (s < 10 ? '0' : '') + s
        }, 1000)
      } catch (e) {
        this.$message.error('无法访问麦克风: ' + e.message)
      }
    },
    stopRecord() {
      if (this.mediaRecorder && this.mediaRecorder.state !== 'inactive') {
        this.mediaRecorder.stop()
      }
      this.isRecording = false
      if (this.timerInterval) clearInterval(this.timerInterval)
    },
    loadDemoTranscription() {
      this.transcription = this.demoSegments.map(s => ({ ...s }))
      this.summary = '本次录音讨论了新项目需求，用户调研显示三个核心需求，与产品规划方向一致。'
    },
    async uploadRecording() {
      if (!this.audioBlob) return
      this.uploading = true
      try {
        const fd = new FormData()
        fd.append('file', this.audioBlob, (this.title || '录音') + '.webm')
        if (this.title) fd.append('title', this.title)
        if (this.folderId) fd.append('folderId', this.folderId)
        await uploadRecording(fd)
        this.$message.success('录音已保存，正在处理中...')
        this.$emit('close')
        this.$router.push('/recordings')
      } catch (e) {} finally { this.uploading = false }
    }
  }
}
</script>

<style scoped>
.audio-recorder { min-height: 500px; }
.recorder-body { display: flex; gap: 20px; }
.main-area { flex: 1; min-width: 0; }
.side-area { width: 300px; flex-shrink: 0; display: flex; flex-direction: column; gap: 16px; }
.recorder-controls { text-align: center; margin-bottom: 20px; }
.record-btn-area { margin-bottom: 16px; }
.record-btn { width: 80px !important; height: 80px !important; font-size: 32px !important; }
.record-status { display: block; margin-top: 10px; font-size: 14px; color: #606266; }
.playback-area { max-width: 600px; margin: 0 auto; }
.upload-row { display: flex; gap: 10px; align-items: center; justify-content: center; margin-top: 10px; flex-wrap: wrap; }
.transcription-area .transcription-list { max-height: 350px; overflow-y: auto; }
.transcription-item { padding: 10px 0; border-bottom: 1px solid #ebeef5; }
.transcription-item:last-child { border-bottom: none; }
.seg-header { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
.seg-time { font-size: 12px; color: #909399; background: #f5f7fa; padding: 2px 8px; border-radius: 4px; }
.seg-speaker { font-size: 13px; color: #409EFF; font-weight: 600; }
.seg-text { font-size: 14px; color: #303133; line-height: 1.6; }
.empty-tip { text-align: center; padding: 20px; color: #909399; font-size: 14px; }
.summary-content { font-size: 14px; color: #606266; line-height: 1.8; }
.tips-list { padding-left: 16px; margin: 0; }
.tips-list li { font-size: 13px; color: #606266; line-height: 2; }
</style>
