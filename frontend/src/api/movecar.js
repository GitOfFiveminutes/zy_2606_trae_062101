import request from '@/utils/request'

export const createMoveRequest = (data) => {
  return request.post('/api/move/request', data)
}

export const respondToRequest = (id, data) => {
  return request.post(`/api/move/respond/${id}`, data)
}

export const getReceivedRequests = () => {
  return request.get('/api/move/received')
}

export const getSentRequests = () => {
  return request.get('/api/move/sent')
}

export const getRequestDetail = (id) => {
  return request.get(`/api/move/${id}`)
}
