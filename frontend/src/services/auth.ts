import api from './api'

export interface LoginParams {
  username: string
  password: string
}

export interface RegisterParams {
  name: string
  phone: string
  password: string
  role: string
}

export const authService = {
  login: (params: LoginParams) => api.post('/auth/login', params),
  register: (params: RegisterParams) => api.post('/auth/register', params),
  getProfile: () => api.get('/auth/profile'),
  updateProfile: (data: Record<string, unknown>) => api.put('/auth/profile', data),
  uploadAvatar: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/auth/profile/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
  submitVerifyRequest: (data: Record<string, unknown>) => api.post('/auth/verify-request', data),
  myVerifyRequests: () => api.get('/auth/verify-request'),
}
