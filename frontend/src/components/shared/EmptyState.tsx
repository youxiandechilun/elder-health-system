import { Inbox } from 'lucide-react'

interface EmptyStateProps {
  title?: string
  description?: string
}

export default function EmptyState({ title = '暂无数据', description }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-center animate-fade-in">
      <div className="flex items-center justify-center w-16 h-16 rounded-full bg-gray-100 mb-4">
        <Inbox className="w-8 h-8 text-gray-300" />
      </div>
      <p className="text-sm font-medium text-gray-400">{title}</p>
      {description && <p className="mt-1 text-xs text-gray-300">{description}</p>}
    </div>
  )
}
