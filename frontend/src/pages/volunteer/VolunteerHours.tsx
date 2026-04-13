import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'
import EmptyState from '@/components/shared/EmptyState'
import { Skeleton } from '@/components/ui/skeleton'
import { Clock, TrendingUp, Calendar } from 'lucide-react'

export default function VolunteerHours() {
  const { user } = useAuth()
  const [loading, setLoading] = useState(true)
  const [stats, setStats] = useState<any>(null)
  const [monthly, setMonthly] = useState<any[]>([])

  useEffect(() => {
    if (!user?.id) return
    const load = async () => {
      try {
        const [sRes, mRes] = await Promise.all([
          communityService.getVolunteerStats(user.id as number),
          communityService.getStatistics({ volunteerId: user.id }),
        ])
        setStats((sRes as any).data)
        const md = (mRes as any).data
        setMonthly(Array.isArray(md) ? md : md?.monthly || md?.list || [])
      } catch (err: any) {
        toast({ title: '加载失败', description: err.message, variant: 'destructive' })
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [user?.id])

  if (loading) {
    return (
      <div className="page-container">
        <Skeleton className="h-8 w-48" />
        <div className="grid grid-cols-3 gap-4">{[1,2,3].map(i => <Skeleton key={i} className="h-28 rounded-xl" />)}</div>
      </div>
    )
  }

  return (
    <div className="page-container">
      <PageHeader title="服务时长" description="查看您的志愿服务统计" />

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <StatCard title="总服务时长" value={stats?.totalHours ? `${stats.totalHours}h` : '0h'} icon={Clock} color="blue" />
        <StatCard title="本月服务" value={stats?.monthlyHours ? `${stats.monthlyHours}h` : '0h'} icon={TrendingUp} color="teal" />
        <StatCard title="完成任务" value={stats?.completedTasks ?? 0} icon={Calendar} color="green" />
      </div>

      <div className="bg-white rounded-xl border border-gray-100 p-5">
        <h3 className="font-bold text-gray-900 mb-4">月度统计</h3>
        {monthly.length === 0 ? (
          <EmptyState title="暂无统计数据" />
        ) : (
          <div className="space-y-2">
            {monthly.map((m: any, i: number) => (
              <div key={i} className="flex items-center justify-between py-3 px-4 rounded-lg bg-gray-50/50 hover:bg-gray-50 transition-colors">
                <span className="text-sm font-medium text-gray-700">{m.month || m.period || `第${i + 1}月`}</span>
                <div className="flex items-center gap-4">
                  <span className="text-sm text-gray-500">{m.tasks || m.count || 0} 任务</span>
                  <span className="text-sm font-bold text-primary-600">{m.hours || m.totalHours || 0}h</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
