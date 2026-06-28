<template>
  <div>
    <div class="page-header">
      <h3 class="page-title">大模型配置</h3>
      <el-button type="primary" size="small" icon="el-icon-plus" @click="showDialog()">新增配置</el-button>
    </div>
    <el-tabs v-model="activeTab" @tab-click="loadData">
      <el-tab-pane label="语音转文字模型" name="STT" />
      <el-tab-pane label="文本提取模型" name="LLM" />
    </el-tabs>

    <el-table :data="configs" style="width:100%" v-loading="loading">
      <el-table-column prop="modelName" label="模型名称" min-width="150" />
      <el-table-column label="提供商" width="120"><template slot-scope="{ row }">{{ providerLabel(row.provider) }}</template></el-table-column>
      <el-table-column prop="modelId" label="模型标识" width="150" />
      <el-table-column prop="apiUrl" label="API地址" min-width="250" show-overflow-tooltip />
      <el-table-column label="默认" width="80">
        <template slot-scope="{ row }"><el-tag :type="row.isDefault?'success':'info'" size="small">{{ row.isDefault?'是':'否' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template slot-scope="{ row }"><el-tag :type="row.status?'success':'danger'" size="small">{{ row.status?'启用':'禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" icon="el-icon-edit" @click="showDialog(row)">编辑</el-button>
          <el-button type="text" icon="el-icon-delete" style="color:#F56C6C" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="editId?'编辑模型配置':'新增模型配置'" :visible.sync="dialogVisible" width="550px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="模型名称"><el-input v-model="form.modelName" placeholder="如 OpenAI Whisper" /></el-form-item>
        <el-form-item label="模型类型">
          <el-select v-model="form.modelType" style="width:100%">
            <el-option label="语音转文字 (STT)" value="STT" /><el-option label="文本提取 (LLM)" value="LLM" />
          </el-select>
        </el-form-item>
        <el-form-item label="提供商">
          <el-select v-model="form.provider" style="width:100%">
            <el-option label="OpenAI" value="openai" /><el-option label="Azure OpenAI" value="azure" />
            <el-option label="阿里云" value="aliyun" /><el-option label="本地离线" value="local" /><el-option label="自定义" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="API地址"><el-input v-model="form.apiUrl" placeholder="如 https://api.openai.com/v1/audio/transcriptions" /></el-form-item>
        <el-form-item label="API Key"><el-input v-model="form.apiKey" type="password" show-password placeholder="密钥" /></el-form-item>
        <el-form-item label="模型标识"><el-input v-model="form.modelId" placeholder="如 whisper-1 / gpt-4" /></el-form-item>
        <el-form-item label="设为默认"><el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getModelConfigs, createModelConfig, updateModelConfig, deleteModelConfig } from '../api/modelConfig'
export default {
  name: 'ModelConfig',
  data() { return { configs: [], activeTab: 'STT', loading: false, dialogVisible: false, saving: false, editId: null, form: this.defaultForm() } },
  created() { this.loadData() },
  methods: {
    defaultForm() { return { modelName: '', modelType: 'STT', provider: 'openai', apiUrl: '', apiKey: '', modelId: '', isDefault: 0, status: 1 } },
    async loadData() {
      this.loading = true
      try { const r = await getModelConfigs({ modelType: this.activeTab }); this.configs = r.data || [] } catch(e){} finally { this.loading = false }
    },
    showDialog(row) {
      if (row) { this.editId = row.id; this.form = { ...row } } else { this.editId = null; this.form = this.defaultForm(); this.form.modelType = this.activeTab }
      this.dialogVisible = true
    },
    async handleSave() {
      if (!this.form.modelName) { this.$message.warning('请输入模型名称'); return }
      this.saving = true
      try {
        if (this.editId) { await updateModelConfig(this.editId, this.form) } else { await createModelConfig(this.form) }
        this.dialogVisible = false; this.$message.success('保存成功'); this.loadData()
      } catch(e){} finally { this.saving = false }
    },
    async handleDelete(row) { await this.$confirm('确定删除?'); await deleteModelConfig(row.id); this.$message.success('已删除'); this.loadData() },
    providerLabel(p) { const m = { openai:'OpenAI', azure:'Azure', aliyun:'阿里云', local:'本地离线', custom:'自定义' }; return m[p] || p }
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-title { margin: 0; font-size: 20px; color: #303133; }
</style>
