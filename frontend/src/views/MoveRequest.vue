<template>
  <div class="move-request-container">
    <van-nav-bar
      title="发起挪车"
      left-arrow
      @click-left="goBack"
    />

    <div class="page-content">
      <van-tabs v-model:active="activeTab" sticky>
        <van-tab title="扫码挪车" name="code">
          <div class="tab-content">
            <div class="scan-tip">
              <div class="scan-icon">📱</div>
              <p>扫描对方车辆挡风玻璃上的停车码</p>
            </div>

            <van-form @submit="submitByCode">
              <van-cell-group inset>
                <van-field
                  v-model="codeForm.parkingCode"
                  label="停车码"
                  placeholder="请输入或扫描停车码"
                  :rules="[{ required: true, message: '请输入停车码' }]"
                />
              </van-cell-group>

              <van-cell-group inset style="margin-top: 16px">
                <van-field
                  v-model="codeForm.requestLocation"
                  label="您的位置"
                  placeholder="请输入您的停车位置（选填）"
                />
                <van-field
                  v-model="codeForm.requesterPhone"
                  type="tel"
                  label="联系电话"
                  placeholder="请输入您的联系电话（选填）"
                />
              </van-cell-group>

              <div class="submit-btn">
                <van-button round block type="primary" native-type="submit" :loading="loading">
                  发起挪车请求
                </van-button>
              </div>
            </van-form>
          </div>
        </van-tab>

        <van-tab title="车牌挪车" name="plate">
          <div class="tab-content">
            <div class="scan-tip">
              <div class="scan-icon">🚗</div>
              <p>输入对方车牌号发起挪车请求</p>
            </div>

            <van-form @submit="submitByPlate">
              <van-cell-group inset>
                <van-field
                  v-model="plateForm.plateNumber"
                  label="车牌号"
                  placeholder="请输入车牌号"
                  :rules="[{ required: true, message: '请输入车牌号' }]"
                />
              </van-cell-group>

              <van-cell-group inset style="margin-top: 16px">
                <van-field
                  v-model="plateForm.requestLocation"
                  label="您的位置"
                  placeholder="请输入您的停车位置（选填）"
                />
                <van-field
                  v-model="plateForm.requesterPhone"
                  type="tel"
                  label="联系电话"
                  placeholder="请输入您的联系电话（选填）"
                />
              </van-cell-group>

              <div class="submit-btn">
                <van-button round block type="primary" native-type="submit" :loading="loading">
                  发起挪车请求
                </van-button>
              </div>
            </van-form>
          </div>
        </van-tab>
      </van-tabs>
    </div>

    <van-dialog
      v-model:show="showSuccess"
      title="请求已发送"
      show-cancel-button
      :confirm-button-text="查看详情"
      :cancel-button-text="我知道了"
      @confirm="goToDetail"
      @cancel="showSuccess = false"
    >
      <div class="success-dialog">
        <div class="success-icon">✅</div>
        <p>挪车请求已发送给车主</p>
        <p class="tip">请耐心等待车主响应</p>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { createMoveRequest } from '@/api/movecar'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('code')
const loading = ref(false)
const showSuccess = ref(false)
const lastRequestId = ref(null)

const codeForm = reactive({
  parkingCode: '',
  requestLocation: '',
  requesterPhone: ''
})

const plateForm = reactive({
  plateNumber: '',
  requestLocation: '',
  requesterPhone: ''
})

const submitByCode = async () => {
  loading.value = true
  try {
    const data = await createMoveRequest({
      parkingCode: codeForm.parkingCode,
      requestLocation: codeForm.requestLocation,
      requesterPhone: codeForm.requesterPhone
    })
    lastRequestId.value = data.id
    showSuccess.value = true
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const submitByPlate = async () => {
  loading.value = true
  try {
    const data = await createMoveRequest({
      plateNumber: plateForm.plateNumber,
      requestLocation: plateForm.requestLocation,
      requesterPhone: plateForm.requesterPhone
    })
    lastRequestId.value = data.id
    showSuccess.value = true
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goToDetail = () => {
  showSuccess.value = false
  if (lastRequestId.value) {
    if (userStore.isLoggedIn()) {
      router.push(`/move/detail/${lastRequestId.value}`)
    } else {
      router.push('/login')
    }
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  if (route.query.parkingCode) {
    codeForm.parkingCode = route.query.parkingCode
    activeTab.value = 'code'
  }
})
</script>

<style scoped>
.move-request-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.tab-content {
  padding-top: 16px;
}

.scan-tip {
  text-align: center;
  padding: 20px;
  margin: 0 16px 16px;
  background: white;
  border-radius: 12px;
}

.scan-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.scan-tip p {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.submit-btn {
  padding: 24px 16px;
}

.success-dialog {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.success-dialog p {
  margin: 4px 0;
  color: #333;
  font-size: 14px;
}

.success-dialog .tip {
  color: #969799;
  font-size: 12px;
}
</style>
