<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>拾音记</h1>
        <p>智能语音转文字 · AI摘要分析</p>
      </div>
      <el-form :model="form" :rules="rules" ref="loginForm" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" prefix-icon="el-icon-lock" type="password" placeholder="请输入密码" @keyup.enter.native="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width:100%">登 录</el-button>
        </el-form-item>
        <div class="login-actions">
          <el-link type="primary" @click="showRegister">注册新账号</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { login, register } from '../api/auth'
export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false,
      isRegister: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const api = this.isRegister ? register : login
          const res = await api(this.form)
          this.$store.commit('SET_TOKEN', res.data.token)
          this.$store.commit('SET_USER', { userId: res.data.userId, username: res.data.username, nickname: res.data.nickname })
          this.$message.success(this.isRegister ? '注册成功' : '登录成功')
          this.$router.push('/dashboard')
        } catch (e) {} finally { this.loading = false }
      })
    },
    showRegister() {
      this.isRegister = !this.isRegister
      this.$message.info(this.isRegister ? '切换到注册模式' : '切换到登录模式')
    }
  }
}
</script>

<style scoped>
.login-container { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-box { width: 400px; padding: 40px; background: #fff; border-radius: 12px; box-shadow: 0 20px 60px rgba(0,0,0,0.3); }
.login-header { text-align: center; margin-bottom: 30px; }
.login-header h1 { color: #333; font-size: 28px; margin-bottom: 8px; }
.login-header p { color: #999; font-size: 14px; }
.login-actions { text-align: center; margin-top: -10px; }
</style>
