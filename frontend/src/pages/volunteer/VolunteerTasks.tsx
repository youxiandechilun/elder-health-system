import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import StatusBadge from '@/components/shared/StatusBadge'
import EmptyState from '@/components/shared/EmptyState'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { MapPin, Clock, HandHeart } from 'lucide-react'

interface TaskRow {
  id: number; title: string; description: string; serviceType: string; status: string
  address: string; deadline: string; commission: number; createdAt: string
  [key: string]: unknown
}

export default function VolunteerTasks() {
  const [tab, setTab] = useState('available')
  const [list, setList] = useState<TaskRow[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = tab === 'available'
        ? await communityService.listTasks('open')
        : await communityService.listTasks(undefined)
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [tab])

  const handleGrab = async (id: number) => {
    try {
      await communityService.grabTask(id)
      toast({ title: '接单成功', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '接单失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleComplete = async (id: number) => {
    try {
      await communityService.completeTask(id, '')
      toast({ title: '已提交完成', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleCheckIn = async (id: number) => {
    try {
      await communityService.checkInTask(id)
      toast({ title: '签到成功', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '签到失败', description: err.message, variant: 'destructive' })
    }
  }

  return (
    <div className="page-container">
      <PageHeader title="任务大厅" description="浏览可接任务，管理我的服务" />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="available">可接任务</TabsTrigger>
          <TabsTrigger value="mine">我的任务</TabsTrigger>
        </TabsList>
      </Tabs>

      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="h-40 rounded-xl" />)}
        </div>
      ) : !list.length ? (
        <EmptyState title={tab === 'available' ? '暂无可接任务' : '暂无我的任务'} />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {list.map((task) => (
            <div key={task.id} className="bg-white rounded-xl border border-gray-100 p-5 hover:shadow-md transition-shadow animate-slide-up">
              <div className="flex items-start justify-between">
                <div>
                  <h3 className="font-bold text-gray-900">{task.title}</h3>
                  <p className="mt-1 text-sm text-gray-500 line-clamp-2">{task.description}</p>
                </div>
                <StatusBadge
                  status={task.status === 'open' ? 'info' : task.status === 'completed' ? 'success' : 'warning'}
                  text={task.status === 'open' ? '待接单' : task.status === 'in_progress' ? '进行中' : task.status === 'completed' ? '已完成' : task.status}
                />
              </div>
              <div className="mt-3 flex flex-wrap gap-3 text-xs text-gray-400">
                {task.serviceType && <span className="flex items-center gap-1"><HandHeart className="h-3.5 w-3.5" />{task.serviceType}</span>}
                {task.address && <span className="flex items-center gap-1"><MapPin className="h-3.5 w-3.5" />{task.address}</span>}
                {task.deadline && <span className="flex items-center gap-1"><Clock className="h-3.5 w-3.5" />{formatDate(task.deadline)}</span>}
              </div>
              <div className="mt-4 flex justify-end gap-2">
                {task.status === 'open' && tab === 'available' && (
                  <Button size="sm" onClick={() => handleGrab(task.id)}>立即接单</Button>
                )}
                {task.status === 'assigned' && tab === 'mine' && (
                  <Button size="sm" variant="outline" onClick={() => handleCheckIn(task.id)}>签到</Button>
                )}
                {task.status === 'in_progress' && tab === 'mine' && (
                  <Button size="sm" onClick={() => handleComplete(task.id)}>完成任务</Button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
