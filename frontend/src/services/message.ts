import api from './api'

export const messageService = {
  unreadCount: () => api.get('/messages/unread-count'),
  list: (type?: string) => api.get('/messages', { params: { type } }),
  markRead: (id: number) => api.put(`/messages/${id}/read`),
  markAllRead: () => api.put('/messages/read-all'),
  send: (data: Record<string, unknown>) => api.post('/messages', data),

  listFamilyMessages: () => api.get('/messages/family'),
  sendFamilyMessage: (data: Record<string, unknown>) => api.post('/messages/family', data),
  markFamilyMessageRead: (id: number) => api.put(`/messages/family/${id}/read`),
}
