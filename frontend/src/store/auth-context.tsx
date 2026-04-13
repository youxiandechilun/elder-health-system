import { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react'
import { authService } from '@/services/auth'
import { ROLE_ROUTE_MAP } from '@/lib/utils'

export interface User {
  id: number
  name: string
  phone: string
  role: string
  avatar?: string
  verified?: number
  status?: number
  communityId?: number
  [key: string]: unknown
}

interface AuthState {
  user: User | null
  token: string | null
  loading: boolean
  login: (username: string, password: string) => Promise<string>
  register: (data: { name: string; phone: string; password: string; role: string }) => Promise<void>
  logout: () => void
  refreshProfile: () => Promise<void>
  getHomeRoute: () => string
}

const AuthContext = createContext<AuthState | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(() => {
    const saved = localStorage.getItem('user')
    return saved ? JSON.parse(saved) : null
  })
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))
  const [loading, setLoading] = useState(false)

  const getHomeRoute = useCallback(() => {
    if (!user) return '/login'
    return ROLE_ROUTE_MAP[user.role] || '/elder'
  }, [user])

  const refreshProfile = useCallback(async () => {
    if (!token) return
    try {
      const res: any = await authService.getProfile()
      const raw = res.data
      const u: User = { ...raw, role: (raw.role || '').toLowerCase() }
      setUser(u)
      localStorage.setItem('user', JSON.stringify(u))
    } catch {
      // ignore
    }
  }, [token])

  const login = useCallback(async (username: string, password: string): Promise<string> => {
    setLoading(true)
    try {
      const res: any = await authService.login({ username, password })
      const data = res.data
      const t = data.token
      const raw = data.user || data
      const u: User = { ...raw, role: (raw.role || '').toLowerCase() }
      setToken(t)
      setUser(u)
      localStorage.setItem('token', t)
      localStorage.setItem('user', JSON.stringify(u))
      return ROLE_ROUTE_MAP[u.role] || '/elder'
    } finally {
      setLoading(false)
    }
  }, [])

  const register = useCallback(async (data: { name: string; phone: string; password: string; role: string }) => {
    setLoading(true)
    try {
      await authService.register(data)
    } finally {
      setLoading(false)
    }
  }, [])

  const logout = useCallback(() => {
    setToken(null)
    setUser(null)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }, [])

  useEffect(() => {
    if (token && !user) {
      refreshProfile()
    }
  }, [token, user, refreshProfile])

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, refreshProfile, getHomeRoute }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
