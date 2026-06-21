<template>
  <div class="move-records-container">
    <van-nav-bar
      title="挪车记录"
      left-arrow
      @click-left="goBack"
    />

    <div class="page-content">
      <van-tabs v-model:active="activeTab" sticky>
        <van-tab title="收到的请求" name="received">
          <div v-if="loading" class="loading-tip">
            <van-loading type="spinner" />
          </div>
          <div v-else-if="receivedList.length > 0" class="record-list">
            <div
              v-for="item in receivedList"
              :key="item.id"
              class="record-card"
              @click="goDetail(item.id)"
            >
              <div class="card-header">
                <span class="plate">{{ item.plateNumber }}</span>
                <span class="status-badge" :class="getStatusClass(item.responseStatus)">
                  {{ item.displayStatus || getStatusText(item.responseStatus) }}
                </span>
              </div>
              <div class="card-body">
                <div class="info-row">
                  <span class="label">请求人</span>
                  <span class="value">{{ item.requesterPhone || '匿名' }}</span>
                </div>
                <div class="info-row">
                  <span class="label">位置</span>
                  <span class="value">{{ item.requestLocation || '未填写' }}</span>
                </div>
                <div class="info-row">
                  <span class="label">请求时间</span>
                  <span class="value">{{ formatDateTime(item.requestTime) }}</span>
                </div>
              </div>
              <div v-if="item.responseStatus === 'PENDING'" class="card-footer">
                <van-button size="small" type="primary" @click.stop="respondRequest(item)">
                  去响应
                </van-button>
              </div>
            </div>
          </div>
          <div v-else class="empty-tip">
            <div class="empty-icon">📭</div>
            <span>暂无收到的挪车请求</span>
          </div>
        </van-tab>

        <van-tab title="发起的请求" name="sent">
          <div v-if="loading" class="loading-tip">
            <van-loading type="spinner" />
          </div>
          <div v-else-if="sentList.length > 0" class="record-list">
            <div
              v-for="item in sentList"
              :key="item.id"
              class="record-card"
              @click="goDetail(item.id)"
            >
              <div class="card-header">
                <span class="plate">{{ item.plateNumber }}</span>
                <span class="status-badge" :class="getStatusClass(item.responseStatus)">
                  {{ item.displayStatus || getStatusText(item.responseStatus) }}
                </span>
              </div>
              <div class="card-body">
                <div class="info-row">
                  <span class="label">车主电话</span>
                  <span class="value">{{ item.vehicleOwnerPhone || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="label">请求位置</span>
                  <span class="value">{{ item.requestLocation || '未填写' }}</span>
                </div>
                <div class="info-row">
                  <span class="label">请求时间</span>
                  <span class="value">{{ formatDateTime(item.requestTime) }}</span>
                </div>
                <div v-if="item.responseStatus !== 'PENDING'" class="info-row">
                  <span class="label">响应时间</span>
                  <span class="value">{{ formatDateTime(item.responseTime) }}</span>
                </div>
              </div>
              <div v-if="item.responseRemark" class="card-remark">
                回复：{{ item.responseRemark }}
              </div>
            </div>
          </div>
          <div v-else class="empty-tip">
            <div class="empty-icon">📤</div>
            <span>暂无发起的挪车请求</span>
          </div>
        </van-tab>
      </van-tabs>
    </div>

    <van-tabbar v-model="activeTabBar" route>
      <van-tabbar-item to="/home" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item to="/vehicles" icon="shop-o">车辆</van-tabbar-item>
      <van-tabbar-item to="/move/records" icon="orders-o">记录</van-tabbar-item>
      <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>

    <van-action-sheet
      v-model:show="showActionSheet"
      title="响应挪车请求"
      :actions="responseActions"
      cancel-text="取消"
      @select="onResponseSelect"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getReceivedRequests, getSentRequests, respondToRequest } from '@/api/movecar'

const router = useRouter()

const activeTab = ref('received')
const activeTabBar = ref(2)
const loading = ref(false)
const receivedList = ref([])
const sentList = ref([])
const showActionSheet = ref(false)
const currentRequest = ref(null)

const responseActions = [
  { name: '已出发，请稍等', value: 'DEPARTED' },
  { name: '5分钟内到达', value: 'ARRIVED' },
  { name: '无法挪车', value: 'UNABLE' }
]

const loadData = async () => {
  loading.value = true
  try {
    const [received, sent] = await Promise.all([
      getReceivedRequests().catch(() => []),
      getSentRequests().catch(() => [])
    ])
    receivedList.value = received || []
    sentList.value = sent || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const formatDateTime = (time) => {
  if (!time) return '-'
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

const goDetail = (id) => {
  router.push(`/move/detail/${id}`)
}

const respondRequest = (item) => {
  currentRequest.value = item
  showActionSheet.value = true
}

const onResponseSelect = async (action) => {
  if (!currentRequest.value) return

  try {
    await respondToRequest(currentRequest.value.id, {
      responseStatus: action.value
    })
    showToast('响应成功')
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.move-records-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 50px;
}

.page-content {
  padding-bottom: 20px;
}

.loading-tip {
  text-align: center;
  padding: 60px 0;
}

.record-list {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f2f2;
}

.plate {
  font-size: 18px;
  font-weight: bold;
  color: #1989fa;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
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

.card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.info-row .label {
  color: #969799;
}

.info-row .value {
  color: #333;
}

.card-footer {
  margin-top: 12px;
  text-align: right;
}

.card-remark {
  margin-top: 12px;
  padding: 8px 12px;
  background: #f7f8fa;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
}

.empty-tip {
  text-align: center;
  padding: 80px 0;
  color: #969799;
  font-size: 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.empty-icon {
  font-size: 48px;
}
</style>
