import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '@/store/auth-context'

interface AuthGuardProps {
  children: React.ReactNode
  allowedRoles?: string[]
}

export function AuthGuard({ children, allowedRoles }: AuthGuardProps) {
  const { user, token } = useAuth()
  const location = useLocation()

  if (!token || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (allowedRoles && !allowedRoles.includes(user.role?.toLowerCase())) {
    return <Navigate to="/403" replace />
  }

  return <>{children}</>
}

export function GuestGuard({ children }: { children: React.ReactNode }) {
  const { user, token, getHomeRoute } = useAuth()

  if (token && user) {
    return <Navigate to={getHomeRoute()} replace />
  }

  return <>{children}</>
}
