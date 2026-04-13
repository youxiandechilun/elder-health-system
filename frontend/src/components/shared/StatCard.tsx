import type { LucideIcon } from 'lucide-react'
import { cn } from '@/lib/utils'

interface StatCardProps {
  title: string
  value: string | number
  icon: LucideIcon
  trend?: string
  color?: 'teal' | 'amber' | 'red' | 'blue' | 'green' | 'gray'
}

const colorMap = {
  teal: 'bg-teal-50 text-teal-600',
  amber: 'bg-amber-50 text-amber-600',
  red: 'bg-red-50 text-red-600',
  blue: 'bg-sky-50 text-sky-600',
  green: 'bg-emerald-50 text-emerald-600',
  gray: 'bg-gray-50 text-gray-600',
}

export default function StatCard({ title, value, icon: Icon, trend, color = 'teal' }: StatCardProps) {
  return (
    <div className="stat-card flex items-start gap-4">
      <div className={cn('flex items-center justify-center w-11 h-11 rounded-xl', colorMap[color])}>
        <Icon className="w-5 h-5" />
      </div>
      <div className="flex-1 min-w-0">
        <p className="text-sm text-gray-500 truncate">{title}</p>
        <p className="mt-1 text-2xl font-bold text-gray-900">{value}</p>
        {trend && <p className="mt-0.5 text-xs text-gray-400">{trend}</p>}
      </div>
    </div>
  )
}
