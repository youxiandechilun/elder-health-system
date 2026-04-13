import { useToast } from '@/hooks/use-toast'
import { X, CheckCircle, AlertCircle, Info } from 'lucide-react'
import { cn } from '@/lib/utils'
import { useEffect, useState } from 'react'

function ToastItem({ toast: t, onDismiss }: { toast: { id: string; title: string; description?: string; variant?: string }; onDismiss: (id: string) => void }) {
  const [show, setShow] = useState(false)

  useEffect(() => {
    requestAnimationFrame(() => setShow(true))
  }, [])

  const handleDismiss = () => {
    setShow(false)
    setTimeout(() => onDismiss(t.id), 200)
  }

  const icon = t.variant === 'destructive'
    ? <AlertCircle className="h-5 w-5 text-red-500 shrink-0" />
    : t.variant === 'success'
      ? <CheckCircle className="h-5 w-5 text-green-500 shrink-0" />
      : <Info className="h-5 w-5 text-primary-500 shrink-0" />

  return (
    <div
      className={cn(
        'flex items-start gap-3 w-full max-w-sm px-4 py-3 rounded-xl shadow-xl border bg-white transition-all duration-200 ease-out',
        show ? 'opacity-100 translate-y-0' : 'opacity-0 -translate-y-3',
        t.variant === 'destructive' && 'border-red-100',
        t.variant === 'success' && 'border-green-100',
        (!t.variant || t.variant === 'default') && 'border-gray-200',
      )}
    >
      <div className="pt-0.5">{icon}</div>
      <div className="flex-1 min-w-0">
        <p className="text-sm font-semibold text-gray-900">{t.title}</p>
        {t.description && (
          <p className="text-sm text-gray-500 mt-0.5 leading-relaxed">{t.description}</p>
        )}
      </div>
      <button
        onClick={handleDismiss}
        className="shrink-0 p-0.5 rounded-md text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors"
      >
        <X className="h-4 w-4" />
      </button>
    </div>
  )
}

export function Toaster() {
  const { toasts, dismiss } = useToast()

  if (toasts.length === 0) return null

  return (
    <div className="fixed top-6 left-1/2 -translate-x-1/2 z-[100] flex flex-col items-center gap-2 pointer-events-none">
      {toasts.map((t) => (
        <div key={t.id} className="pointer-events-auto">
          <ToastItem toast={t} onDismiss={dismiss} />
        </div>
      ))}
    </div>
  )
}
