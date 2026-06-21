<template>
  <div class="login-container">
    <div class="login-header">
      <div class="logo">🚗</div>
      <h1 class="title">社区临时停车互助</h1>
      <p class="subtitle">邻里互助，便捷挪车</p>
    </div>

    <div class="login-form">
      <van-form @submit="onLogin">
        <van-cell-group inset>
          <van-field
            v-model="form.phone"
            type="tel"
            label="手机号"
            placeholder="请输入手机号"
            :rules="[{ required: true, message: '请输入手机号' }]"
          />
          <van-field
            v-model="form.password"
            type="password"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
        </van-cell-group>
        <div class="login-btn">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            登录
          </van-button>
        </div>
      </van-form>

      <div class="login-footer">
        <span class="text-gray">还没有账号？</span>
        <span class="register-link" @click="goRegister">立即注册</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const form = reactive({
  phone: '',
  password: ''
})

const onLogin = async () => {
  loading.value = true
  try {
    await userStore.login(form.phone, form.password)
    showToast('登录成功')
    setTimeout(() => {
      router.push('/home')
    }, 1000)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1989fa 0%, #0066cc 100%);
  padding: 60px 24px 24px;
}

.login-header {
  text-align: center;
  margin-bottom: 48px;
}

.logo {
  font-size: 64px;
  margin-bottom: 16px;
}

.title {
  color: white;
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 8px;
}

.subtitle {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.login-form {
  background: white;
  border-radius: 20px;
  padding: 32px 24px;
}

.login-btn {
  margin: 24px 0 16px;
}

.login-footer {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
}

.register-link {
  color: #1989fa;
  margin-left: 4px;
  cursor: pointer;
}
</style>
