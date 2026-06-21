<template>
  <div class="vehicles-container">
    <van-nav-bar
      title="我的车辆"
      left-arrow
      @click-left="goBack"
    >
      <template #right>
        <span class="add-btn" @click="goAdd">添加</span>
      </template>
    </van-nav-bar>

    <div class="page-content">
      <div v-if="loading" class="loading-tip">
        <van-loading type="spinner" />
      </div>

      <div v-else-if="vehicles.length > 0" class="vehicle-list">
        <div
          v-for="vehicle in vehicles"
          :key="vehicle.id"
          class="vehicle-card"
        >
          <div class="vehicle-header">
            <div class="plate">{{ vehicle.plateNumber }}</div>
            <div class="actions">
              <span class="action-btn edit" @click="editVehicle(vehicle)">编辑</span>
              <span class="action-btn delete" @click="deleteVehicle(vehicle)">删除</span>
            </div>
          </div>
          <div class="vehicle-detail">
            <div class="detail-item">
              <span class="label">车型</span>
              <span class="value">{{ vehicle.carType || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">颜色</span>
              <span class="value">{{ vehicle.color || '未设置' }}</span>
            </div>
          </div>
          <div class="vehicle-actions">
            <van-button
              size="small"
              type="primary"
              block
              @click="goParking(vehicle)"
            >
              去停车
            </van-button>
          </div>
        </div>
      </div>

      <div v-else class="empty-state">
        <div class="empty-icon">🚗</div>
        <div class="empty-text">还没有绑定车辆</div>
        <van-button type="primary" round @click="goAdd">添加车辆</van-button>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getVehicles, deleteVehicle as deleteVehicleApi } from '@/api/vehicle'

const router = useRouter()

const activeTab = ref(1)
const loading = ref(true)
const vehicles = ref([])

const loadVehicles = async () => {
  loading.value = true
  try {
    const data = await getVehicles()
    vehicles.value = data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const goAdd = () => {
  router.push('/vehicle/add')
}

const editVehicle = (vehicle) => {
  router.push({
    path: '/vehicle/add',
    query: { id: vehicle.id }
  })
}

const deleteVehicle = async (vehicle) => {
  try {
    await showConfirmDialog({
      title: '确认删除',
      message: `确定要删除车辆 ${vehicle.plateNumber} 吗？`
    })
    await deleteVehicleApi(vehicle.id)
    showToast('删除成功')
    loadVehicles()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const goParking = (vehicle) => {
  router.push({
    path: '/parking/register',
    query: { vehicleId: vehicle.id }
  })
}

onMounted(() => {
  loadVehicles()
})
</script>

<style scoped>
.vehicles-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 50px;
}

.add-btn {
  color: #1989fa;
  font-size: 14px;
  cursor: pointer;
}

.page-content {
  padding: 16px;
}

.loading-tip {
  text-align: center;
  padding: 60px 0;
}

.vehicle-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.vehicle-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.vehicle-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f2f2;
}

.plate {
  font-size: 20px;
  font-weight: bold;
  color: #1989fa;
}

.actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  font-size: 13px;
  cursor: pointer;
}

.action-btn.edit {
  color: #1989fa;
}

.action-btn.delete {
  color: #ee0a24;
}

.vehicle-detail {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.label {
  font-size: 12px;
  color: #969799;
}

.value {
  font-size: 14px;
  color: #333;
}

.vehicle-actions {
  margin-top: 12px;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-text {
  color: #969799;
  font-size: 14px;
  margin-bottom: 24px;
}
</style>
