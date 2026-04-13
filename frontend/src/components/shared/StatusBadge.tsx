import { cn } from '@/lib/utils'

type Status = 'success' | 'warning' | 'error' | 'info' | 'default'

const styles: Record<Status, string> = {
  success: 'bg-emerald-50 text-emerald-700 ring-emerald-600/10',
  warning: 'bg-amber-50 text-amber-700 ring-amber-600/10',
  error: 'bg-red-50 text-red-700 ring-red-600/10',
  info: 'bg-sky-50 text-sky-700 ring-sky-600/10',
  default: 'bg-gray-50 text-gray-700 ring-gray-600/10',
}

interface StatusBadgeProps {
  status: Status
  text: string
  className?: string
}

export default function StatusBadge({ status, text, className }: StatusBadgeProps) {
  return (
    <span
      className={cn(
        'inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ring-1 ring-inset',
        styles[status],
        className,
      )}
    >
      {text}
    </span>
  )
}
