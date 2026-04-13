import api from './api'

export const communityService = {
  listNotices: () => api.get('/notices'),
  createNotice: (data: Record<string, unknown>) => api.post('/community/notices', data),
  markNoticeRead: (id: number) => api.put(`/notices/${id}/read`),
  listReadNoticeIds: () => api.get('/notices/read-ids'),

  listActivities: (params?: Record<string, unknown>) => api.get('/community/activities', { params }),
  createActivity: (data: Record<string, unknown>) => api.post('/community/activities', data),
  publishActivity: (id: number) => api.put(`/community/activities/${id}/publish`),
  cancelActivity: (id: number, reason: string) => api.put(`/community/activities/${id}/cancel`, null, { params: { reason } }),
  listParticipants: (id: number, status?: string) => api.get(`/community/activities/${id}/participants`, { params: { status } }),
  checkInActivity: (id: number, data: Record<string, unknown>) => api.post(`/community/activities/${id}/checkin`, data),
  getAttendanceSummary: (id: number) => api.get(`/community/activities/${id}/attendance-summary`),

  elderActivities: (params?: Record<string, unknown>) => api.get('/elder/activities', { params }),
  elderSignup: (id: number) => api.post(`/elder/activities/${id}/signup`),
  elderCancelSignup: (id: number, reason: string) => api.put(`/elder/activities/${id}/cancel-signup`, null, { params: { reason } }),
  elderActivityRecords: (range?: string) => api.get('/elder/activities/my-records', { params: { range } }),
  elderCheckIn: (id: number, token: string) => api.post(`/elder/activities/${id}/checkin`, { token }),

  createAppointment: (data: Record<string, unknown>) => api.post('/appointments', data),
  listAppointments: () => api.get('/appointments'),
  cancelAppointment: (id: number) => api.delete(`/appointments/${id}`),
  rateAppointment: (id: number, rating: number, review: string) => api.put(`/appointments/${id}/rate`, { rating, review }),

  createConsult: (data: Record<string, unknown>) => api.post('/consults', data),
  listConsults: () => api.get('/consults'),
  replyConsult: (id: number, reply: string) => api.put(`/community/consults/${id}/reply`, { reply }),

  listRecords: (elderId?: number) => api.get('/records', { params: { elderId } }),
  addRecord: (data: Record<string, unknown>) => api.post('/records', data),

  listTasks: (status?: string) => api.get('/volunteer/tasks', { params: { status } }),
  listCommunityTasks: (status?: string) => api.get('/community/tasks', { params: { status } }),
  createTask: (data: Record<string, unknown>) => api.post('/api/tasks', data),
  publishTask: (id: number) => api.put(`/api/tasks/${id}/publish`),
  grabTask: (id: number) => api.post(`/api/tasks/${id}/grab`),
  assignTask: (id: number, volunteerId: number) => api.put(`/api/tasks/${id}/assign`, { volunteerId }),
  checkInTask: (id: number) => api.put(`/api/tasks/${id}/checkin`),
  completeTask: (id: number, evidence: string) => api.put(`/api/tasks/${id}/complete`, { evidence }),
  confirmTask: (id: number) => api.put(`/api/tasks/${id}/confirm`),
  cancelTask: (id: number, reason: string) => api.put(`/api/tasks/${id}/cancel`, { reason }),

  listElders: () => api.get('/community/elders'),
  dashboardStats: () => api.get('/community/stats'),
  adminStats: () => api.get('/admin/stats'),

  createComplaint: (data: Record<string, unknown>) => api.post('/api/complaints', data),
  listComplaints: (status?: string) => api.get('/api/complaints', { params: { status } }),
  getComplaintDetail: (id: number) => api.get(`/api/complaints/${id}`),
  handleComplaint: (id: number, data: Record<string, unknown>) => api.put(`/api/complaints/${id}/handle`, data),

  createAddressToken: (data: Record<string, unknown>) => api.post('/api/address/token', data),
  listAddressTokens: (elderId?: number, viewerId?: number) => api.get('/api/address/tokens', { params: { elderId, viewerId } }),
  revokeAddressToken: (id: number) => api.put(`/api/address/token/${id}/revoke`),
  listAddressLogs: (elderId?: number, viewerId?: number) => api.get('/api/address/logs', { params: { elderId, viewerId } }),
  addressStats: (elderId?: number, viewerId?: number) => api.get('/api/address/stats', { params: { elderId, viewerId } }),

  getVolunteerStats: (volunteerId: number) => api.get(`/api/volunteer/statistics`, { params: { volunteerId } }),
  getStatistics: (params?: Record<string, unknown>) => api.get('/api/statistics/time', { params }),
}
