import { useEffect, useState } from 'react'
import { Skeleton } from '@/components/ui/skeleton'
import { communityService } from '@/services/community'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import { Clock, CheckCircle, Star, ListTodo } from 'lucide-react'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'

export default function VolunteerDashboard() {
  const { user } = useAuth()
  const [loading, setLoading] = useState(true)
  const [stats, setStats] = useState<any>(null)
  const [openTasks, setOpenTasks] = useState(0)

  useEffect(() => {
    const load = async () => {
      try {
        const [statsRes, tasksRes] = await Promise.all([
          user?.id ? communityService.getVolunteerStats(user.id as number) : Promise.resolve({ data: null }),
          communityService.listTasks('open'),
        ])
        setStats((statsRes as any).data)
        const tasks = (tasksRes as any).data
        setOpenTasks(Array.isArray(tasks) ? tasks.length : 0)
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
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          {[1, 2, 3, 4].map(i => <Skeleton key={i} className="h-28 rounded-xl" />)}
        </div>
      </div>
    )
  }

  return (
    <div className="page-container">
      <PageHeader title="志愿者工作台" description="您的服务数据概览" />
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard title="可抢任务" value={openTasks} icon={ListTodo} color="teal" />
        <StatCard title="已完成任务" value={stats?.completedTasks ?? '-'} icon={CheckCircle} color="green" />
        <StatCard title="服务时长" value={stats?.totalHours ? `${stats.totalHours}h` : '-'} icon={Clock} color="blue" />
        <StatCard title="平均评分" value={stats?.avgRating ?? '-'} icon={Star} color="amber" />
      </div>
    </div>
  )
}
