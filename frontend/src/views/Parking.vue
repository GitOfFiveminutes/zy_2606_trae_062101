<template>
  <div class="parking-container">
    <van-nav-bar
      title="临时停车"
      left-arrow
      @click-left="goBack"
    >
      <template #right>
        <span class="register-btn" @click="goRegister">登记</span>
      </template>
    </van-nav-bar>

    <div class="page-content">
      <div v-if="activeParking" class="active-parking-card">
        <div class="card-header">
          <span class="status-badge active">进行中</span>
          <span class="start-time">{{ formatDate(activeParking.startTime) }}</span>
        </div>
        <div class="plate-number">{{ activeParking.plateNumber }}</div>
        <div class="parking-info">
          <div class="info-item">
            <span class="label">停车位置</span>
            <span class="value">{{ activeParking.parkingLocation || '未设置' }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话</span>
            <span class="value">{{ activeParking.contactPhone }}</span>
          </div>
          <div class="info-item">
            <span class="label">预计时长</span>
            <span class="value">{{ activeParking.expectedDuration ? activeParking.expectedDuration + ' 分钟' : '未设置' }}</span>
          </div>
        </div>
        <div class="card-actions">
          <van-button type="primary" block @click="viewParkingCode">
            查看停车码
          </van-button>
          <van-button type="danger" block @click="endParking">
            结束停车
          </van-button>
        </div>
      </div>

      <div class="section">
        <div class="section-title">历史记录</div>
        <div v-if="loading" class="loading-tip">
          <van-loading type="spinner" />
        </div>
        <div v-else-if="historyList.length > 0" class="history-list">
          <div
            v-for="item in historyList"
            :key="item.id"
            class="history-item"
          >
            <div class="history-header">
              <span class="plate">{{ item.plateNumber }}</span>
              <span class="status-badge" :class="item.isActive ? 'active' : 'ended'">
                {{ item.isActive ? '进行中' : '已结束' }}
              </span>
            </div>
            <div class="history-info">
              <span>{{ formatDate(item.startTime) }}</span>
              <span v-if="item.parkingLocation"> · {{ item.parkingLocation }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-tip text-gray">
          暂无停车记录
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getMyParkingRecords, endParking as endParkingApi } from '@/api/parking'

const router = useRouter()

const loading = ref(true)
const records = ref([])

const activeParking = ref(null)
const historyList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const data = await getMyParkingRecords()
    records.value = data || []
    activeParking.value = data.find(item => item.isActive) || null
    historyList.value = data.filter(item => !item.isActive)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const formatDate = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  return `${month}月${day}日 ${hour}:${minute}`
}

const goBack = () => {
  router.back()
}

const goRegister = () => {
  router.push('/parking/register')
}

const viewParkingCode = () => {
  if (activeParking.value) {
    router.push(`/parking/code/${activeParking.value.parkingCode}`)
  }
}

const endParking = async () => {
  if (!activeParking.value) return
  try {
    await showConfirmDialog({
      title: '确认结束',
      message: '确定要结束本次停车吗？'
    })
    await endParkingApi(activeParking.value.id)
    showToast('停车已结束')
    loadData()
  } catch (e) {
    // 取消
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.parking-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.register-btn {
  color: #1989fa;
  font-size: 14px;
  cursor: pointer;
}

.page-content {
  padding: 16px;
}

.active-parking-card {
  background: linear-gradient(135deg, #1989fa 0%, #0066cc 100%);
  border-radius: 16px;
  padding: 20px;
  color: white;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
}

.status-badge.active {
  background: rgba(255, 255, 255, 0.25);
  color: white;
}

.status-badge.ended {
  background: #f2f2f2;
  color: #969799;
}

.start-time {
  font-size: 12px;
  opacity: 0.8;
}

.plate-number {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 16px;
  letter-spacing: 2px;
}

.parking-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.info-item .label {
  opacity: 0.8;
}

.card-actions {
  display: flex;
  gap: 12px;
}

.card-actions .van-button {
  flex: 1;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.loading-tip {
  text-align: center;
  padding: 40px 0;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  padding: 12px;
  background: #f7f8fa;
  border-radius: 8px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.plate {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.history-info {
  font-size: 12px;
  color: #969799;
}

.empty-tip {
  text-align: center;
  padding: 40px 0;
  font-size: 14px;
}
</style>
