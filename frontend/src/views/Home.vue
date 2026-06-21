<template>
  <div class="home-container">
    <div class="home-header">
      <div class="user-info">
        <div class="avatar">{{ avatarText }}</div>
        <div class="user-detail">
          <div class="nickname">{{ userStore.userInfo.nickname || '用户' }}</div>
          <div class="phone">{{ userStore.userInfo.phone }}</div>
        </div>
      </div>
    </div>

    <div class="quick-actions">
      <div class="action-card" @click="goParking">
        <div class="action-icon parking-icon">🅿️</div>
        <div class="action-title">临时停车</div>
        <div class="action-desc">登记停车，生成停车码</div>
      </div>
      <div class="action-card" @click="goMoveRequest">
        <div class="action-icon move-icon">📢</div>
        <div class="action-title">发起挪车</div>
        <div class="action-desc">扫码或输入车牌号</div>
      </div>
    </div>

    <div class="section">
      <div class="section-title">
        <span>我的车辆</span>
        <span class="more" @click="goVehicles">查看全部 ></span>
      </div>
      <div v-if="vehicles.length > 0" class="vehicle-list">
        <div
          v-for="vehicle in vehicles.slice(0, 3)"
          :key="vehicle.id"
          class="vehicle-item"
        >
          <div class="plate-number">{{ vehicle.plateNumber }}</div>
          <div class="vehicle-info">{{ vehicle.carType || '未设置' }} · {{ vehicle.color || '未设置' }}</div>
        </div>
      </div>
      <div v-else class="empty-tip">
        <span>还没有绑定车辆</span>
        <van-button type="primary" size="small" @click="goAddVehicle">去添加</van-button>
      </div>
    </div>

    <div class="section">
      <div class="section-title">
        <span>挪车记录</span>
        <span class="more" @click="goMoveRecords">查看全部 ></span>
      </div>
      <div v-if="recentRecords.length > 0" class="record-list">
        <div
          v-for="record in recentRecords.slice(0, 3)"
          :key="record.id"
          class="record-item"
          @click="goRecordDetail(record.id)"
        >
          <div class="record-left">
            <div class="record-plate">{{ record.plateNumber }}</div>
            <div class="record-time">{{ formatTime(record.requestTime) }}</div>
          </div>
          <div class="record-status" :class="getStatusClass(record.responseStatus)">
            {{ record.displayStatus || getStatusText(record.responseStatus) }}
          </div>
        </div>
      </div>
      <div v-else class="empty-tip text-gray">
        暂无挪车记录
      </div>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getVehicles } from '@/api/vehicle'
import { getReceivedRequests } from '@/api/movecar'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref(0)
const vehicles = ref([])
const recentRecords = ref([])

const avatarText = computed(() => {
  const nickname = userStore.userInfo.nickname || '用户'
  return nickname.charAt(0).toUpperCase()
})

const loadData = async () => {
  try {
    const [vData, rData] = await Promise.all([
      getVehicles(),
      getReceivedRequests().catch(() => [])
    ])
    vehicles.value = vData || []
    recentRecords.value = rData || []
  } catch (e) {
    console.error(e)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待响应',
    DEPARTED: '已出发',
    ARRIVED: '已到达',
    UNABLE: '无法挪车'
  }
  return map[status] || status
}

const getStatusClass = (status) => {
  const map = {
    PENDING: 'status-pending',
    DEPARTED: 'status-departed',
    ARRIVED: 'status-arrived',
    UNABLE: 'status-unable'
  }
  return map[status] || ''
}

const goParking = () => {
  router.push('/parking')
}

const goMoveRequest = () => {
  router.push('/move/request')
}

const goVehicles = () => {
  router.push('/vehicles')
}

const goAddVehicle = () => {
  router.push('/vehicle/add')
}

const goMoveRecords = () => {
  router.push('/move/records')
}

const goRecordDetail = (id) => {
  router.push(`/move/detail/${id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 50px;
}

.home-header {
  background: linear-gradient(135deg, #1989fa 0%, #0066cc 100%);
  padding: 40px 20px 60px;
  color: white;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  margin-right: 16px;
}

.user-detail {
  flex: 1;
}

.nickname {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
}

.phone {
  font-size: 14px;
  opacity: 0.8;
}

.quick-actions {
  display: flex;
  gap: 12px;
  padding: 0 16px;
  margin-top: -40px;
  position: relative;
  z-index: 10;
}

.action-card {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  text-align: center;
  cursor: pointer;
}

.action-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.action-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 12px;
  color: #969799;
}

.section {
  margin: 16px;
  background: white;
  border-radius: 12px;
  padding: 16px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.more {
  font-size: 12px;
  color: #969799;
  font-weight: normal;
  cursor: pointer;
}

.vehicle-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.vehicle-item {
  padding: 12px;
  background: #f7f8fa;
  border-radius: 8px;
}

.plate-number {
  font-size: 18px;
  font-weight: bold;
  color: #1989fa;
  margin-bottom: 4px;
}

.vehicle-info {
  font-size: 12px;
  color: #969799;
}

.empty-tip {
  text-align: center;
  color: #969799;
  font-size: 14px;
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f7f8fa;
  border-radius: 8px;
  cursor: pointer;
}

.record-plate {
  font-size: 15px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.record-time {
  font-size: 12px;
  color: #969799;
}

.record-status {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
}

.status-pending {
  background: #fff7e6;
  color: #ff976a;
}

.status-departed {
  background: #e6f7ff;
  color: #1989fa;
}

.status-arrived {
  background: #f0fff4;
  color: #07c160;
}

.status-unable {
  background: #fef0f0;
  color: #ee0a24;
}
</style>
