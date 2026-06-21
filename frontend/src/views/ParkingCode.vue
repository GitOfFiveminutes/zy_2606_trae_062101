<template>
  <div class="parking-code-container">
    <van-nav-bar
      title="停车码"
      left-arrow
      @click-left="goBack"
    />

    <div v-if="loading" class="loading-container">
      <van-loading type="spinner" size="32px" />
      <span class="loading-text">加载中...</span>
    </div>

    <div v-else-if="error" class="error-container">
      <div class="error-icon">⚠️</div>
      <div class="error-text">{{ error }}</div>
      <van-button type="primary" size="small" @click="loadParkingInfo">重新加载</van-button>
    </div>

    <div v-else-if="parkingInfo" class="code-content">
      <div class="code-card">
        <div class="card-header">
          <div class="plate-number">{{ parkingInfo.plateNumber }}</div>
          <div class="status-badge" :class="parkingInfo.isActive ? 'active' : 'ended'">
            {{ parkingInfo.isActive ? '停车中' : '已结束' }}
          </div>
        </div>

        <div class="qrcode-section">
          <div class="qrcode-box">
            <canvas ref="qrcodeCanvas"></canvas>
          </div>
          <div class="code-text">
            停车码：<span class="code">{{ parkingInfo.parkingCode }}</span>
          </div>
        </div>

        <div class="info-section">
          <div class="info-row">
            <span class="label">开始时间</span>
            <span class="value">{{ formatDateTime(parkingInfo.startTime) }}</span>
          </div>
          <div class="info-row" v-if="parkingInfo.expectedDuration">
            <span class="label">预计时长</span>
            <span class="value">{{ parkingInfo.expectedDuration }} 分钟</span>
          </div>
          <div class="info-row">
            <span class="label">联系电话</span>
            <span class="value">{{ parkingInfo.contactPhone }}</span>
          </div>
          <div class="info-row" v-if="parkingInfo.parkingLocation">
            <span class="label">停车位置</span>
            <span class="value">{{ parkingInfo.parkingLocation }}</span>
          </div>
        </div>

        <div class="tip-text">
          💡 请将此停车码展示在挡风玻璃内侧，方便他人扫码联系您挪车
        </div>
      </div>

      <div class="action-buttons">
        <van-button type="primary" block round @click="goMoveRequest">
          发起挪车请求
        </van-button>
        <van-button
          v-if="parkingInfo.isActive"
          type="danger"
          block
          round
          @click="onEndParking"
          :loading="endingLoading"
        >
          结束停车
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import QRCode from 'qrcode'
import { getParkingByCode, endParking } from '@/api/parking'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const endingLoading = ref(false)
const parkingInfo = ref(null)
const qrcodeCanvas = ref(null)
const error = ref('')

const loadParkingInfo = async () => {
  loading.value = true
  error.value = ''
  try {
    const code = route.params.code
    console.log('加载停车码，code:', code)
    const data = await getParkingByCode(code)
    console.log('停车码数据:', data)
    parkingInfo.value = data

    await nextTick()
    generateQRCode()
  } catch (e) {
    console.error('加载停车码失败:', e)
    error.value = e.message || '加载停车信息失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const generateQRCode = async () => {
  if (!qrcodeCanvas.value || !parkingInfo.value) return

  const code = parkingInfo.value.parkingCode
  const scanUrl = `${window.location.origin}/parking/code/${code}`

  try {
    await QRCode.toCanvas(qrcodeCanvas.value, scanUrl, {
      width: 200,
      margin: 2,
      color: {
        dark: '#333333',
        light: '#ffffff'
      }
    })
  } catch (e) {
    console.error('二维码生成失败', e)
  }
}

const formatDateTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

const goBack = () => {
  router.back()
}

const goMoveRequest = () => {
  router.push({
    path: '/move/request',
    query: { parkingCode: parkingInfo.value.parkingCode }
  })
}

const onEndParking = async () => {
  try {
    await showConfirmDialog({
      title: '确认结束',
      message: '确定要结束本次停车吗？'
    })
    endingLoading.value = true
    await endParking(parkingInfo.value.id)
    showToast('停车已结束')
    loadParkingInfo()
  } catch (e) {
    // 取消
  } finally {
    endingLoading.value = false
  }
}

onMounted(() => {
  loadParkingInfo()
})
</script>

<style scoped>
.parking-code-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
  gap: 16px;
}

.loading-text {
  color: #969799;
  font-size: 14px;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
  gap: 16px;
}

.error-icon {
  font-size: 48px;
}

.error-text {
  color: #ee0a24;
  font-size: 14px;
  text-align: center;
  padding: 0 20px;
}

.code-content {
  padding: 20px 16px;
}

.code-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px dashed #f2f2f2;
}

.plate-number {
  font-size: 24px;
  font-weight: bold;
  color: #1989fa;
  letter-spacing: 2px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-badge.active {
  background: #e6f7ff;
  color: #1989fa;
}

.status-badge.ended {
  background: #f2f2f2;
  color: #969799;
}

.qrcode-section {
  text-align: center;
  padding: 20px 0;
}

.qrcode-box {
  display: inline-block;
  padding: 12px;
  background: white;
  border: 1px solid #f2f2f2;
  border-radius: 8px;
  margin-bottom: 12px;
}

.qrcode-box canvas {
  display: block;
}

.code-text {
  font-size: 14px;
  color: #666;
}

.code {
  font-family: monospace;
  font-size: 18px;
  font-weight: bold;
  color: #333;
  letter-spacing: 2px;
}

.info-section {
  margin-top: 20px;
  padding: 16px 0;
  border-top: 1px solid #f2f2f2;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
}

.info-row .label {
  color: #969799;
}

.info-row .value {
  color: #333;
}

.tip-text {
  margin-top: 16px;
  padding: 12px;
  background: #fff7e6;
  border-radius: 8px;
  font-size: 13px;
  color: #ad6800;
  line-height: 1.5;
  text-align: center;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 24px;
}
</style>
