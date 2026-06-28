<template>
  <el-container class="layout-container">
    <el-aside width="240px" class="layout-aside">
      <div class="logo-area">
        <h2>拾音记</h2>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF" class="side-menu">
        <el-menu-item index="/dashboard">
          <i class="el-icon-monitor"></i><span>控制台</span>
        </el-menu-item>
        <el-menu-item index="/recordings">
          <i class="el-icon-headset"></i><span>所有录音</span>
        </el-menu-item>
        <el-menu-item index="/important">
          <i class="el-icon-star-off"></i><span>重要标记</span>
        </el-menu-item>
        <el-menu-item index="/deleted">
          <i class="el-icon-delete"></i><span>最近删除</span>
        </el-menu-item>
        <el-menu-item index="/model-config">
          <i class="el-icon-setting"></i><span>模型配置</span>
        </el-menu-item>
        <div class="menu-divider"></div>
        <div class="folder-header">
          <span>文件夹</span>
          <el-button type="text" icon="el-icon-plus" @click="showFolderDialog" class="folder-add-btn"></el-button>
        </div>
        <el-menu-item v-for="folder in folders" :key="folder.id" :index="'/folder/' + folder.id" class="folder-item">
          <i class="el-icon-folder" :style="{ color: folder.color }"></i>
          <span>{{ folder.name }}</span>
          <span class="folder-actions">
            <el-button type="text" icon="el-icon-edit" size="mini" @click.stop="editFolder(folder)"></el-button>
            <el-button type="text" icon="el-icon-delete" size="mini" @click.stop="removeFolder(folder)"></el-button>
          </span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left"></div>
        <div class="header-right">
          <el-button type="primary" icon="el-icon-upload2" size="small" @click="showUploadDialog">上传录音</el-button>
          <el-button type="success" icon="el-icon-microphone" size="small" @click="showRecordDialog">开始录音</el-button>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-dropdown">
              <i class="el-icon-user"></i> {{ nickname || username }}
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog title="上传录音" :visible.sync="uploadVisible" width="500px">
      <el-form :model="uploadForm">
        <el-form-item label="录音标题">
          <el-input v-model="uploadForm.title" placeholder="可选，留空则使用文件名" />
        </el-form-item>
        <el-form-item label="选择文件夹">
          <el-select v-model="uploadForm.folderId" placeholder="不选择" clearable style="width:100%">
            <el-option v-for="f in folders" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-upload action="#" :auto-upload="false" :on-change="handleFileChange" :limit="1" accept="audio/*,.wav,.mp3,.m4a,.ogg,.flac,.aac">
            <el-button size="small" type="primary">选择音频文件</el-button>
            <div slot="tip" class="el-upload__tip">支持 wav/mp3/m4a/ogg/flac 格式</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">上传</el-button>
      </div>
    </el-dialog>

    <el-dialog title="网页录音" :visible.sync="recordVisible" width="80%" top="5vh" :close-on-click-modal="false">
      <audio-recorder @close="recordVisible = false" :folders="folders" />
    </el-dialog>

    <el-dialog title="新建文件夹" :visible.sync="folderVisible" width="400px">
      <el-form :model="folderForm">
        <el-form-item label="名称"><el-input v-model="folderForm.name" /></el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="folderForm.color" :predefine="['#409EFF','#67C23A','#E6A23C','#F56C6C','#909399','#9b59b6','#1abc9c','#e74c3c']" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="folderVisible = false">取消</el-button>
        <el-button type="primary" @click="saveFolder">保存</el-button>
      </div>
    </el-dialog>
  </el-container>
</template>

<script>
import { getFolders, createFolder, updateFolder, deleteFolder } from '../api/folder'
import { uploadRecording } from '../api/recording'
import AudioRecorder from '../components/AudioRecorder.vue'

export default {
  name: 'Layout',
  components: { AudioRecorder },
  data() {
    return {
      folders: [],
      uploadVisible: false,
      recordVisible: false,
      folderVisible: false,
      uploading: false,
      uploadForm: { title: '', folderId: null, file: null },
      folderForm: { id: null, name: '', color: '#409EFF' },
      editingFolder: false
    }
  },
  computed: {
    activeMenu() { return this.$route.path },
    username() { return this.$store.state.username },
    nickname() { return this.$store.state.nickname }
  },
  created() { this.loadFolders() },
  methods: {
    async loadFolders() {
      const res = await getFolders()
      this.folders = res.data || []
    },
    showUploadDialog() {
      this.uploadForm = { title: '', folderId: null, file: null }
      this.uploadVisible = true
    },
    showRecordDialog() { this.recordVisible = true },
    showFolderDialog() {
      this.folderForm = { id: null, name: '', color: '#409EFF' }
      this.editingFolder = false
      this.folderVisible = true
    },
    editFolder(folder) {
      this.folderForm = { id: folder.id, name: folder.name, color: folder.color }
      this.editingFolder = true
      this.folderVisible = true
    },
    async removeFolder(folder) {
      await this.$confirm('确定删除文件夹 ' + folder.name + ' ?')
      await deleteFolder(folder.id)
      this.$message.success('已删除')
      this.loadFolders()
    },
    async saveFolder() {
      if (!this.folderForm.name) { this.$message.warning('请输入名称'); return }
      if (this.editingFolder) {
        await updateFolder(this.folderForm.id, this.folderForm)
      } else {
        await createFolder(this.folderForm)
      }
      this.folderVisible = false
      this.$message.success('保存成功')
      this.loadFolders()
    },
    handleFileChange(file) { this.uploadForm.file = file.raw },
    async submitUpload() {
      if (!this.uploadForm.file) { this.$message.warning('请选择文件'); return }
      this.uploading = true
      try {
        const fd = new FormData()
        fd.append('file', this.uploadForm.file)
        if (this.uploadForm.title) fd.append('title', this.uploadForm.title)
        if (this.uploadForm.folderId) fd.append('folderId', this.uploadForm.folderId)
        await uploadRecording(fd)
        this.uploadVisible = false
        this.$message.success('上传成功，正在处理中...')
        this.$router.push('/recordings')
      } catch (e) {} finally { this.uploading = false }
    },
    handleCommand(cmd) {
      if (cmd === 'logout') {
        this.$store.commit('LOGOUT')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.layout-aside { background: #304156; overflow-y: auto; }
.logo-area { height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; border-bottom: 1px solid rgba(255,255,255,0.1); }
.logo-area h2 { font-size: 18px; margin: 0; }
.side-menu { border-right: none; }
.menu-divider { height: 1px; background: rgba(255,255,255,0.1); margin: 10px 20px; }
.folder-header { display: flex; justify-content: space-between; align-items: center; padding: 10px 20px; color: #bfcbd9; font-size: 12px; }
.folder-add-btn { color: #bfcbd9 !important; padding: 0; }
.folder-item { position: relative; }
.folder-item .folder-actions { position: absolute; right: 10px; top: 50%; transform: translateY(-50%); display: none; }
.folder-item:hover .folder-actions { display: inline; }
.layout-header { background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-dropdown { cursor: pointer; color: #606266; font-size: 14px; }
.layout-main { background: #f5f7fa; padding: 20px; overflow-y: auto; }
</style>
