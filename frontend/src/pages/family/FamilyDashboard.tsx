import { useEffect, useState } from 'react'
import { Skeleton } from '@/components/ui/skeleton'
import { healthService } from '@/services/health'
import { messageService } from '@/services/message'
import { toast } from '@/hooks/use-toast'
import { Heart, MapPin, MessageCircle, AlertTriangle } from 'lucide-react'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'

export default function FamilyDashboard() {
  const [loading, setLoading] = useState(true)
  const [alerts, setAlerts] = useState(0)
  const [unread, setUnread] = useState(0)

  useEffect(() => {
    const load = async () => {
      try {
        const [alertRes, msgRes] = await Promise.all([
          healthService.listAlerts(),
          messageService.unreadCount(),
        ])
        const alertData = (alertRes as any).data
        setAlerts(Array.isArray(alertData) ? alertData.length : alertData || 0)
        setUnread((msgRes as any).data || 0)
      } catch (err: any) {
        toast({ title: '加载失败', description: err.message, variant: 'destructive' })
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  if (loading) {
    return (
      <div className="page-container">
        <Skeleton className="h-8 w-48" />
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          {[1, 2, 3, 4].map(i => <Skeleton key={i} className="h-28 rounded-xl" />)}
        </div>
      </div>
    )
  }

  return (
    <div className="page-container">
      <PageHeader title="亲属工作台" description="关爱家中长者，实时了解健康状况" />
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard title="已绑定长者" value={1} icon={Heart} color="red" trend="位长者" />
        <StatCard title="位置追踪" value="正常" icon={MapPin} color="teal" />
        <StatCard title="未读留言" value={unread} icon={MessageCircle} color="blue" />
        <StatCard title="健康预警" value={alerts} icon={AlertTriangle} color={alerts > 0 ? 'red' : 'green'} trend={alerts > 0 ? '条待关注' : '暂无预警'} />
      </div>
    </div>
  )
}
