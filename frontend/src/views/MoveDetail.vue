<template>
  <div class="move-detail-container">
    <van-nav-bar
      title="挪车详情"
      left-arrow
      @click-left="goBack"
    />

    <div v-if="loading" class="loading-container">
      <van-loading type="spinner" size="32px" />
    </div>

    <div v-else-if="detail" class="detail-content">
      <div class="status-card" :class="getStatusClass(detail.responseStatus)">
        <div class="status-icon">{{ getStatusIcon(detail.responseStatus) }}</div>
        <div class="status-text">{{ detail.displayStatus || getStatusText(detail.responseStatus) }}</div>
        <div class="status-time">
          {{ detail.responseStatus === 'PENDING' ? '等待车主响应' : `响应于 ${formatDateTime(detail.responseTime)}` }}
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">车辆信息</div>
        <div class="plate-number">{{ detail.plateNumber }}</div>
        <div class="vehicle-info">
          {{ detail.carType || '未设置车型' }} · {{ detail.color || '未设置颜色' }}
        </div>
      </div>

      <div class="info-card">
        <div class="card-title">请求信息</div>
        <div class="info-row">
          <span class="label">请求人</span>
          <span class="value">{{ detail.requesterPhone || '匿名用户' }}</span>
        </div>
        <div class="info-row">
          <span class="label">请求位置</span>
          <span class="value">{{ detail.requestLocation || '未填写' }}</span>
        </div>
        <div class="info-row">
          <span class="label">请求时间</span>
          <span class="value">{{ formatDateTime(detail.requestTime) }}</span>
        </div>
      </div>

      <div v-if="detail.responseStatus !== 'PENDING'" class="info-card">
        <div class="card-title">响应信息</div>
        <div class="info-row">
          <span class="label">响应状态</span>
          <span class="value" :class="getStatusTextClass(detail.responseStatus)">
            {{ detail.displayStatus || getStatusText(detail.responseStatus) }}
          </span>
        </div>
        <div v-if="detail.responseRemark" class="info-row">
          <span class="label">备注</span>
          <span class="value">{{ detail.responseRemark }}</span>
        </div>
        <div class="info-row">
          <span class="label">响应时间</span>
          <span class="value">{{ formatDateTime(detail.responseTime) }}</span>
        </div>
      </div>

      <div v-if="isOwner && detail.responseStatus === 'PENDING'" class="action-section">
        <div class="action-title">响应挪车请求</div>
        <div class="action-buttons">
          <van-button type="primary" block round @click="respond('DEPARTED')">
            已出发，请稍等
          </van-button>
          <van-button type="success" block round @click="respond('ARRIVED')">
            5分钟内到达
          </van-button>
          <van-button type="default" block round @click="respond('UNABLE')">
            无法挪车
          </van-button>
        </div>
      </div>
    </div>

    <van-dialog
      v-model:show="showRemarkDialog"
      title="添加备注"
      show-cancel-button
      :confirm-button-text="提交"
      @confirm="submitWithRemark"
      @cancel="showRemarkDialog = false"
    >
      <van-field
        v-model="remarkText"
        type="textarea"
        rows="4"
        placeholder="请输入备注信息（选填）"
        maxlength="200"
        show-word-limit
      />
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getRequestDetail, respondToRequest } from '@/api/movecar'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const detail = ref(null)
const showRemarkDialog = ref(false)
const remarkText = ref('')
const pendingStatus = ref('')

const isOwner = computed(() => {
  if (!detail.value || !userStore.userInfo.userId) return false
  return detail.value.vehicleOwnerId === userStore.userInfo.userId
})

const loadDetail = async () => {
  loading.value = true
  try {
    const data = await getRequestDetail(route.params.id)
    detail.value = data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const formatDateTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

const getStatusText = (status) => {
  const map = {
    PENDING: '等待响应',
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

const getStatusTextClass = (status) => {
  const map = {
    PENDING: 'text-warning',
    DEPARTED: 'text-primary',
    ARRIVED: 'text-success',
    UNABLE: 'text-danger'
  }
  return map[status] || ''
}

const getStatusIcon = (status) => {
  const map = {
    PENDING: '⏳',
    DEPARTED: '🚗',
    ARRIVED: '✅',
    UNABLE: '❌'
  }
  return map[status] || '📋'
}

const respond = (status) => {
  if (status === 'UNABLE') {
    pendingStatus.value = status
    showRemarkDialog.value = true
  } else {
    doRespond(status, '')
  }
}

const submitWithRemark = () => {
  doRespond(pendingStatus.value, remarkText.value)
  showRemarkDialog.value = false
}

const doRespond = async (status, remark) => {
  try {
    await respondToRequest(route.params.id, {
      responseStatus: status,
      responseRemark: remark
    })
    showToast('响应成功')
    loadDetail()
  } catch (e) {
    console.error(e)
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.move-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.loading-container {
  text-align: center;
  padding: 100px 0;
}

.detail-content {
  padding: 16px;
}

.status-card {
  background: white;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  margin-bottom: 16px;
}

.status-card.status-pending {
  background: linear-gradient(135deg, #ff976a 0%, #ff6b35 100%);
  color: white;
}

.status-card.status-departed {
  background: linear-gradient(135deg, #1989fa 0%, #0066cc 100%);
  color: white;
}

.status-card.status-arrived {
  background: linear-gradient(135deg, #07c160 0%, #06ad56 100%);
  color: white;
}

.status-card.status-unable {
  background: linear-gradient(135deg, #ee0a24 0%, #c40010 100%);
  color: white;
}

.status-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.status-text {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.status-time {
  font-size: 13px;
  opacity: 0.85;
}

.info-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
}

.card-title {
  font-size: 15px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.plate-number {
  font-size: 24px;
  font-weight: bold;
  color: #1989fa;
  margin-bottom: 6px;
  letter-spacing: 2px;
}

.vehicle-info {
  font-size: 13px;
  color: #969799;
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

.action-section {
  background: white;
  border-radius: 12px;
  padding: 20px 16px;
  margin-top: 24px;
}

.action-title {
  font-size: 15px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  text-align: center;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
</style>
