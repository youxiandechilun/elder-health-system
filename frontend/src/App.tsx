import { RouterProvider } from 'react-router-dom'
import { AuthProvider } from '@/store/auth-context'
import { Toaster } from '@/components/Toaster'
import { router } from '@/app/router'

export default function App() {
  return (
    <AuthProvider>
      <RouterProvider router={router} />
      <Toaster />
    </AuthProvider>
  )
}
