import api from './api'

export const medicationService = {
  list: (elderId?: number) => api.get('/meds', { params: { elderId } }),
  add: (data: Record<string, unknown>) => api.post('/meds', data),
  update: (id: number, data: Record<string, unknown>) => api.put(`/meds/${id}`, data),
  remove: (id: number) => api.delete(`/meds/${id}`),
  stop: (id: number) => api.put(`/meds/${id}/stop`),
  resume: (id: number) => api.put(`/meds/${id}/resume`),
  checkin: (medId: number) => api.post(`/meds/${medId}/checkin`),
  checkinHistory: (limit = 20) => api.get('/meds/checkins', { params: { limit } }),
  adherence: (month?: string) => api.get('/meds/adherence', { params: { month } }),
  todayReminders: () => api.get('/meds/reminders/today'),
}
