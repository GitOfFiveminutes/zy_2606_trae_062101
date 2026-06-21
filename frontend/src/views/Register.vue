<template>
  <div class="register-container">
    <van-nav-bar
      title="注册"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="register-content">
      <h2 class="page-title">创建账号</h2>
      <p class="page-desc">注册后可绑定车辆、发起挪车请求</p>

      <van-form @submit="onRegister">
        <van-cell-group inset>
          <van-field
            v-model="form.phone"
            type="tel"
            label="手机号"
            placeholder="请输入手机号"
            :rules="[{ required: true, message: '请输入手机号' }]"
          />
          <van-field
            v-model="form.nickname"
            label="昵称"
            placeholder="请输入昵称（选填）"
          />
          <van-field
            v-model="form.password"
            type="password"
            label="密码"
            placeholder="请输入密码（6-20位）"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
          <van-field
            v-model="form.confirmPassword"
            type="password"
            label="确认密码"
            placeholder="请再次输入密码"
            :rules="[{ required: true, message: '请确认密码' }]"
          />
        </van-cell-group>

        <div class="register-btn">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            注册
          </van-button>
        </div>
      </van-form>

      <div class="register-footer">
        <span class="text-gray">已有账号？</span>
        <span class="login-link" @click="goLogin">立即登录</span>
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
  nickname: '',
  password: '',
  confirmPassword: ''
})

const onRegister = async () => {
  if (form.password !== form.confirmPassword) {
    showToast('两次密码输入不一致')
    return
  }
  if (form.password.length < 6) {
    showToast('密码长度不能少于6位')
    return
  }

  loading.value = true
  try {
    await userStore.register(form.phone, form.password, form.nickname)
    showToast('注册成功，请登录')
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const goLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.register-content {
  padding: 24px 16px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.page-desc {
  color: #969799;
  font-size: 14px;
  margin-bottom: 24px;
}

.register-btn {
  margin: 24px 0 16px;
}

.register-footer {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
}

.login-link {
  color: #1989fa;
  margin-left: 4px;
  cursor: pointer;
}
</style>
