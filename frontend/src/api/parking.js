import request from '@/utils/request'

export const registerParking = (data) => {
  return request.post('/api/parking/register', data)
}

export const getMyParkingRecords = () => {
  return request.get('/api/parking/my')
}

export const getParkingByCode = (code) => {
  return request.get(`/api/parking/scan/${code}`)
}

export const getActiveParking = (vehicleId) => {
  return request.get(`/api/parking/vehicle/${vehicleId}/active`)
}

export const endParking = (id) => {
  return request.put(`/api/parking/${id}/end`)
}
