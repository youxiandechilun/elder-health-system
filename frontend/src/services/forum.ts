import api from './api'

export const forumService = {
  listChannels: () => api.get('/forum/channels'),
  channelMembers: (id: number) => api.get(`/forum/channels/${id}/members`),
  joinChannel: (id: number) => api.post(`/forum/channels/${id}/join`),
  quitChannel: (id: number) => api.delete(`/forum/channels/${id}/join`),
  myChannels: () => api.get('/forum/my/channels'),

  listPosts: (channelId?: number, page = 1, size = 20) =>
    api.get('/forum/posts', { params: { channelId, page, size } }),
  getPost: (id: number) => api.get(`/forum/posts/${id}`),
  createPost: (data: Record<string, unknown>) => api.post('/forum/posts', data),
  editPost: (id: number, data: Record<string, unknown>) => api.put(`/forum/posts/${id}`, data),
  deletePost: (id: number) => api.delete(`/forum/posts/${id}`),

  addComment: (postId: number, data: Record<string, unknown>) => api.post(`/forum/posts/${postId}/comment`, data),
  likePost: (id: number) => api.post(`/forum/posts/${id}/like`),
  unlikePost: (id: number) => api.delete(`/forum/posts/${id}/like`),
  favoritePost: (id: number) => api.post(`/forum/posts/${id}/favorite`),
  unfavoritePost: (id: number) => api.delete(`/forum/posts/${id}/favorite`),
  reportPost: (id: number, reason: string) => api.post(`/forum/posts/${id}/report`, { reason }),

  searchPosts: (q: string) => api.get('/forum/search', { params: { q } }),
  myPosts: () => api.get('/forum/my'),
  myFavorites: () => api.get('/forum/my/favorites'),
  myMentions: () => api.get('/forum/my/mentions'),
  postMedia: (id: number) => api.get(`/forum/posts/${id}/media`),
}
