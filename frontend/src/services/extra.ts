import api from './api'

export const extraService = {
  bindElder: (elderPhone: string) => api.post('/family/binding', { elderPhone }),
  listElders: () => api.get('/family/elders'),
  unbindElder: (elderId: number) => api.delete(`/family/binding/${elderId}`),
  elderProfile: (id: number) => api.get(`/family/elder/${id}/profile`),
  updateElderProfile: (id: number, data: Record<string, unknown>) => api.put(`/family/elder/${id}/profile`, data),

  listContacts: () => api.get('/contacts'),
  saveContact: (data: Record<string, unknown>) => api.post('/contacts', data),
  updateContact: (id: number, data: Record<string, unknown>) => api.put(`/contacts/${id}`, data),
  deleteContact: (id: number) => api.delete(`/contacts/${id}`),

  reportLocation: (data: Record<string, unknown>) => api.post('/elder/location', data),
  tracks: (elderId: number, date?: string) => api.get(`/family/elder/${elderId}/tracks`, { params: { date } }),
  geofence: (elderId: number, data: Record<string, unknown>) => api.post(`/family/elder/${elderId}/geofence`, data),

  createSos: (data: Record<string, unknown>) => api.post('/elder/sos', data),
  sosHistory: () => api.get('/elder/sos/history'),
  cancelSos: (id: number) => api.put(`/elder/sos/${id}/cancel`),
}
