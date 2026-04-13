import { useState, useCallback } from 'react'

export interface Toast {
  id: string
  title: string
  description?: string
  variant?: 'default' | 'success' | 'destructive'
}

let toastListeners: ((toast: Toast) => void)[] = []
let globalDismissListeners: ((id: string) => void)[] = []

export function toast(t: Omit<Toast, 'id'>) {
  const id = Date.now().toString() + Math.random().toString(36).slice(2)
  toastListeners.forEach((fn) => fn({ ...t, id }))
  setTimeout(() => {
    globalDismissListeners.forEach((fn) => fn(id))
  }, 3000)
}

export function useToast() {
  const [toasts, setToasts] = useState<Toast[]>([])

  const addToast = useCallback((t: Toast) => {
    setToasts((prev) => [...prev, t])
  }, [])

  const dismiss = useCallback((id: string) => {
    setToasts((prev) => prev.filter((t) => t.id !== id))
  }, [])

  useState(() => {
    toastListeners.push(addToast)
    globalDismissListeners.push(dismiss)
    return () => {
      toastListeners = toastListeners.filter((fn) => fn !== addToast)
      globalDismissListeners = globalDismissListeners.filter((fn) => fn !== dismiss)
    }
  })

  return { toasts, dismiss }
}
