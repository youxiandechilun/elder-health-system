import api from './api'

export const healthService = {
  saveBp: (data: { systolic: number; diastolic: number; elderId?: number }) => api.post('/health/bp', data),
  latestBp: (elderId?: number) => api.get('/health/bp/latest', { params: { elderId } }),
  listBp: (elderId?: number, limit = 37) => api.get('/health/bp/list', { params: { elderId, limit } }),

  saveGlucose: (data: { type: string; value: number; elderId?: number }) => api.post('/health/glucose', data),
  latestGlucose: (elderId?: number) => api.get('/health/glucose/latest', { params: { elderId } }),
  listGlucose: (elderId?: number, limit = 37) => api.get('/health/glucose/list', { params: { elderId, limit } }),

  saveHr: (data: { value: number; elderId?: number }) => api.post('/health/hr', data),
  listHr: (elderId?: number, limit = 37) => api.get('/health/hr/list', { params: { elderId, limit } }),

  saveBody: (data: { height: number; weight: number; elderId?: number }) => api.post('/health/body', data),
  listBody: (elderId?: number, limit = 37) => api.get('/health/body/list', { params: { elderId, limit } }),

  saveSleep: (data: { sleepStart: string; sleepEnd: string; quality: number }) => api.post('/health/sleep', data),
  listSleep: (limit = 14) => api.get('/health/sleep/list', { params: { limit } }),

  saveActivity: (data: { activityType: string; duration: number; calories?: number }) => api.post('/health/activity', data),
  listActivity: (limit = 14) => api.get('/health/activity/list', { params: { limit } }),

  saveDiet: (data: Record<string, unknown>) => api.post('/health/diet', data),
  listDiet: (limit = 30) => api.get('/health/diet/list', { params: { limit } }),

  saveMedicalHistory: (data: Record<string, unknown>) => api.post('/health/medical-history', data),
  listMedicalHistory: (elderId?: number) => api.get('/health/medical-history', { params: { elderId } }),

  listAlerts: (elderId?: number) => api.get('/health/alerts', { params: { elderId } }),
  handleAlert: (id: number, status: string) => api.put(`/health/alerts/${id}`, { status }),

  weeklyReport: (elderId?: number) => api.get('/health/report/weekly', { params: { elderId } }),
  dashboard: (elderId?: number) => api.get('/health/dashboard', { params: { elderId } }),
  history: (elderId?: number) => api.get('/health/history', { params: { elderId } }),
}
