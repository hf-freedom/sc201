import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export default {
  getWarehouses: () => api.get('/warehouses'),
  createWarehouse: (data) => api.post('/warehouses', data),
  freezeWarehouse: (id, until) => api.post(`/warehouses/${id}/freeze`, { until }),
  unfreezeWarehouse: (id) => api.post(`/warehouses/${id}/unfreeze`),
  
  getProducts: () => api.get('/products'),
  createProduct: (data) => api.post('/products', data),
  
  getBatches: () => api.get('/batches'),
  createBatch: (data) => api.post('/batches', data),
  
  getInventories: () => api.get('/inventories'),
  getInventorySummary: (warehouseId, productId) => 
    api.get('/inventories/summary', { params: { warehouseId, productId } }),
  
  getInboundOrders: () => api.get('/inbound'),
  createInboundOrder: (data) => api.post('/inbound', data),
  
  getOutboundOrders: () => api.get('/outbound'),
  createOutboundOrder: (data) => api.post('/outbound', data),
  lockOutboundOrder: (id) => api.post(`/outbound/${id}/lock`),
  approveOutboundOrder: (id) => api.post(`/outbound/${id}/approve`),
  
  getTransferOrders: () => api.get('/transfer'),
  createTransferOrder: (data) => api.post('/transfer', data),
  processTransferOutbound: (id) => api.post(`/transfer/${id}/outbound`),
  markInTransit: (id) => api.post(`/transfer/${id}/in-transit`),
  confirmInbound: (data) => api.post('/transfer/confirm-inbound', data),
  rejectTransfer: (data) => api.post('/transfer/reject', data),
  completeTransfer: (id) => api.post(`/transfer/${id}/complete`),
  
  getAlerts: () => api.get('/alerts'),
  checkAlerts: () => api.post('/alerts/check'),
  
  getExceptions: () => api.get('/exceptions'),
  resolveException: (data) => api.post('/exceptions/resolve', data)
}
