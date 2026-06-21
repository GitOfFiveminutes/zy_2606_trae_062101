<template>
  <div class="parking-register-container">
    <van-nav-bar
      title="停车登记"
      left-arrow
      @click-left="goBack"
    />

    <div class="page-content">
      <van-form @submit="onSubmit">
        <van-cell-group inset title="选择车辆">
          <van-field
            v-model="selectedVehicleText"
            label="车辆"
            placeholder="请选择车辆"
            readonly
            is-link
            @click="showVehiclePicker = true"
          />
        </van-cell-group>

        <van-cell-group inset title="停车信息" style="margin-top: 16px">
          <van-field
            v-model="form.parkingLocation"
            label="停车位置"
            placeholder="请输入停车位置（选填）"
          />
          <van-field
            v-model="form.contactPhone"
            type="tel"
            label="联系电话"
            placeholder="请输入联系电话（选填，默认注册手机号）"
          />
          <van-field
            v-model="durationText"
            label="预计时长"
            placeholder="请选择预计停留时长（选填）"
            readonly
            is-link
            @click="showDurationPicker = true"
          />
        </van-cell-group>

        <div class="tip-box">
          <div class="tip-icon">💡</div>
          <div class="tip-text">
            登记后将生成停车码，可打印或截图放在挡风玻璃前，方便他人联系您挪车
          </div>
        </div>

        <div class="submit-btn">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            生成停车码
          </van-button>
        </div>
      </van-form>
    </div>

    <van-popup v-model:show="showVehiclePicker" position="bottom" round>
      <van-picker
        :columns="vehicleColumns"
        title="选择车辆"
        @confirm="onVehicleConfirm"
        @cancel="showVehiclePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showDurationPicker" position="bottom" round>
      <van-picker
        :columns="durationOptions"
        title="选择时长"
        @confirm="onDurationConfirm"
        @cancel="showDurationPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getVehicles } from '@/api/vehicle'
import { registerParking } from '@/api/parking'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const vehicles = ref([])
const showVehiclePicker = ref(false)
const showDurationPicker = ref(false)
const selectedVehicleId = ref(null)
const selectedDuration = ref(null)

const form = reactive({
  vehicleId: null,
  parkingLocation: '',
  contactPhone: '',
  expectedDuration: null
})

const vehicleColumns = computed(() => {
  return vehicles.value.map(v => ({
    text: v.plateNumber,
    value: v.id
  }))
})

const selectedVehicleText = computed(() => {
  const v = vehicles.value.find(v => v.id === selectedVehicleId.value)
  return v ? v.plateNumber : ''
})

const durationOptions = [
  { text: '30分钟', value: 30 },
  { text: '1小时', value: 60 },
  { text: '2小时', value: 120 },
  { text: '3小时', value: 180 },
  { text: '半天', value: 360 },
  { text: '1天', value: 720 },
  { text: '不确定', value: null }
]

const durationText = computed(() => {
  const opt = durationOptions.find(o => o.value === selectedDuration.value)
  return opt ? opt.text : ''
})

const loadVehicles = async () => {
  try {
    const data = await getVehicles()
    vehicles.value = data || []
    if (route.query.vehicleId) {
      const id = Number(route.query.vehicleId)
      selectedVehicleId.value = id
      form.vehicleId = id
    }
  } catch (e) {
    console.error(e)
  }
}

const onVehicleConfirm = ({ selectedOptions }) => {
  const option = selectedOptions[0]
  selectedVehicleId.value = option.value
  form.vehicleId = option.value
  showVehiclePicker.value = false
}

const onDurationConfirm = ({ selectedOptions }) => {
  const option = selectedOptions[0]
  selectedDuration.value = option.value
  form.expectedDuration = option.value
  showDurationPicker.value = false
}

const onSubmit = async () => {
  if (!form.vehicleId) {
    showToast('请选择车辆')
    return
  }

  loading.value = true
  try {
    const data = await registerParking(form)
    showToast('登记成功')
    setTimeout(() => {
      router.replace(`/parking/code/${data.parkingCode}`)
    }, 1000)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadVehicles()
})
</script>

<style scoped>
.parking-register-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-content {
  padding: 16px 0;
}

.tip-box {
  display: flex;
  gap: 12px;
  margin: 20px 16px;
  padding: 16px;
  background: #fff7e6;
  border-radius: 8px;
}

.tip-icon {
  font-size: 20px;
}

.tip-text {
  flex: 1;
  font-size: 13px;
  color: #ad6800;
  line-height: 1.5;
}

.submit-btn {
  padding: 24px 16px 0;
}
</style>
