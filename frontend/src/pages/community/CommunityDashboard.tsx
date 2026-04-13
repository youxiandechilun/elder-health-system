import { useEffect, useState } from 'react'
import { Skeleton } from '@/components/ui/skeleton'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { Users, ClipboardList, Calendar, MessageSquare } from 'lucide-react'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'

export default function CommunityDashboard() {
  const [loading, setLoading] = useState(true)
  const [stats, setStats] = useState<any>(null)

  useEffect(() => {
    communityService.dashboardStats()
      .then((res: any) => setStats(res.data))
      .catch((err: any) => toast({ title: '加载失败', description: err.message, variant: 'destructive' }))
      .finally(() => setLoading(false))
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
      <PageHeader title="社区工作台" description="社区服务运营数据" />
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard title="辖区长者" value={stats?.elderCount ?? '-'} icon={Users} color="teal" />
        <StatCard title="家属用户" value={stats?.familyCount ?? '-'} icon={ClipboardList} color="amber" />
        <StatCard title="志愿者" value={stats?.volunteerCount ?? '-'} icon={Calendar} color="blue" />
        <StatCard title="今日预警" value={stats?.todayAlerts ?? 0} icon={MessageSquare} color="red" />
      </div>
    </div>
  )
}
