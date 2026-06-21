<template>
  <div class="profile-container">
    <div class="profile-header">
      <div class="avatar">{{ avatarText }}</div>
      <div class="nickname">{{ userStore.userInfo.nickname || '用户' }}</div>
      <div class="phone">{{ userStore.userInfo.phone }}</div>
    </div>

    <div class="menu-list">
      <div class="menu-item" @click="goVehicles">
        <span class="menu-icon">🚗</span>
        <span class="menu-text">我的车辆</span>
        <span class="menu-arrow">></span>
      </div>
      <div class="menu-item" @click="goMoveRecords">
        <span class="menu-icon">📋</span>
        <span class="menu-text">挪车记录</span>
        <span class="menu-arrow">></span>
      </div>
      <div class="menu-item" @click="goParking">
        <span class="menu-icon">🅿️</span>
        <span class="menu-text">停车登记</span>
        <span class="menu-arrow">></span>
      </div>
    </div>

    <div class="logout-section">
      <van-button block round type="danger" @click="onLogout">
        退出登录
      </van-button>
    </div>

    <van-tabbar v-model="activeTab" route>
      <van-tabbar-item to="/home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item to="/vehicles" icon="shop-o">车辆</van-tabbar-item>
      <van-tabbar-item to="/move/records" icon="orders-o">记录</van-tabbar-item>
      <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref(3)

const avatarText = computed(() => {
  const nickname = userStore.userInfo.nickname || '用户'
  return nickname.charAt(0).toUpperCase()
})

const goVehicles = () => {
  router.push('/vehicles')
}

const goMoveRecords = () => {
  router.push('/move/records')
}

const goParking = () => {
  router.push('/parking')
}

const onLogout = async () => {
  try {
    await showConfirmDialog({
      title: '提示',
      message: '确定要退出登录吗？'
    })
    userStore.logout()
    router.push('/login')
  } catch (e) {
    // 取消
  }
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 50px;
}

.profile-header {
  background: linear-gradient(135deg, #1989fa 0%, #0066cc 100%);
  padding: 60px 20px 80px;
  text-align: center;
  color: white;
}

.avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 12px;
}

.nickname {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 4px;
}

.phone {
  font-size: 14px;
  opacity: 0.8;
}

.menu-list {
  margin: -40px 16px 16px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  position: relative;
  z-index: 10;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f2f2f2;
  cursor: pointer;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 20px;
  margin-right: 12px;
}

.menu-text {
  flex: 1;
  font-size: 15px;
  color: #333;
}

.menu-arrow {
  color: #c8c9cc;
  font-size: 14px;
}

.logout-section {
  padding: 0 16px;
  margin-top: 24px;
}
</style>
