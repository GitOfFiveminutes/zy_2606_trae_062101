<template>
  <div class="vehicle-add-container">
    <van-nav-bar
      :title="isEdit ? '编辑车辆' : '添加车辆'"
      left-arrow
      @click-left="goBack"
    />

    <div class="page-content">
      <van-form @submit="onSubmit">
        <van-cell-group inset title="车辆信息">
          <van-field
            v-model="form.plateNumber"
            label="车牌号"
            placeholder="请输入车牌号"
            :rules="[{ required: true, message: '请输入车牌号' }]"
          />
          <van-field
            v-model="form.carType"
            label="车型"
            placeholder="请输入车型（如：大众朗逸）"
          />
          <van-field
            v-model="form.color"
            label="颜色"
            placeholder="请输入车辆颜色"
          />
        </van-cell-group>

        <div class="submit-btn">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            {{ isEdit ? '保存修改' : '确认添加' }}
          </van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { addVehicle, updateVehicle, getVehicle } from '@/api/vehicle'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const form = reactive({
  plateNumber: '',
  carType: '',
  color: ''
})

const isEdit = computed(() => !!route.query.id)

const loadVehicle = async (id) => {
  try {
    const data = await getVehicle(id)
    form.plateNumber = data.plateNumber
    form.carType = data.carType || ''
    form.color = data.color || ''
  } catch (e) {
    console.error(e)
  }
}

const onSubmit = async () => {
  loading.value = true
  try {
    if (isEdit.value) {
      await updateVehicle(route.query.id, form)
      showToast('修改成功')
    } else {
      await addVehicle(form)
      showToast('添加成功')
    }
    setTimeout(() => {
      router.back()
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
  if (isEdit.value) {
    loadVehicle(route.query.id)
  }
})
</script>

<style scoped>
.vehicle-add-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.page-content {
  padding: 16px 0;
}

.submit-btn {
  padding: 24px 16px 0;
}
</style>
