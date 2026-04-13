import api from './api'

export const adminService = {
  listUsers: (role?: string, keyword?: string) => api.get('/admin/users', { params: { role, keyword } }),
  freezeUser: (id: number) => api.put(`/admin/users/${id}/freeze`),
  verifyUser: (id: number, verified: number) => api.put(`/admin/users/${id}/verify`, { verified }),

  moderatePost: (id: number, status: number) => api.put(`/admin/forum/posts/${id}/moderate`, { status }),
  listForumReports: () => api.get('/admin/forum/reports'),
  reviewForumReport: (id: number, data: Record<string, unknown>) => api.put(`/admin/forum/reports/${id}`, data),

  listVerifyRequests: (status?: string) => api.get('/admin/verify-requests', { params: { status } }),
  reviewVerifyRequest: (id: number, data: Record<string, unknown>) => api.put(`/admin/verify-requests/${id}`, data),

  listLoginAudits: (params: Record<string, unknown>) => api.get('/admin/audit/login', { params }),
  listProfileChangeLogs: (params: Record<string, unknown>) => api.get('/admin/audit/profile-changes', { params }),
  listPasswordChangeLogs: (params: Record<string, unknown>) => api.get('/admin/audit/password-changes', { params }),
  listAvatarHistory: (params: Record<string, unknown>) => api.get('/admin/audit/avatar-history', { params }),
  auditSummary: (params: Record<string, unknown>) => api.get('/admin/audit/summary', { params }),

  sensitiveWords: () => api.get('/admin/sensitive-words'),
  addSensitiveWord: (data: Record<string, unknown>) => api.post('/admin/sensitive-words', data),
  deleteSensitiveWord: (id: number) => api.delete(`/admin/sensitive-words/${id}`),

  alertRules: () => api.get('/admin/alert/rules'),
  updateAlertRule: (id: number, data: Record<string, unknown>) => api.put(`/admin/alert/rules/${id}`, data),

  logs: () => api.get('/admin/logs'),
}
