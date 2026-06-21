import request from '@/utils/request'

export const getVehicles = () => {
  return request.get('/api/vehicle')
}

export const addVehicle = (data) => {
  return request.post('/api/vehicle', data)
}

export const updateVehicle = (id, data) => {
  return request.put(`/api/vehicle/${id}`, data)
}

export const deleteVehicle = (id) => {
  return request.delete(`/api/vehicle/${id}`)
}

export const getVehicle = (id) => {
  return request.get(`/api/vehicle/${id}`)
}
