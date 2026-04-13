import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import EmptyState from '@/components/shared/EmptyState'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { MapPin, Clock, Users } from 'lucide-react'

interface ActivityRow {
  id: number; title: string; description: string; location: string
  startTime: string; endTime: string; maxParticipants: number
  currentParticipants: number; status: string; signedUp: boolean
  [key: string]: unknown
}

export default function ElderActivities() {
  const [tab, setTab] = useState('browse')
  const [list, setList] = useState<ActivityRow[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = tab === 'browse'
        ? await communityService.elderActivities({ pageNo: 1, pageSize: 50 })
        : await communityService.elderActivityRecords()
      const data = res.data
      setList(Array.isArray(data) ? data : data?.records || data?.list || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [tab])

  const handleSignup = async (id: number) => {
    try {
      await communityService.elderSignup(id)
      toast({ title: '报名成功', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '报名失败', description: err.message, variant: 'destructive' })
    }
  }

  return (
    <div className="page-container">
      <PageHeader title="社区活动" description="浏览和参加社区组织的各类活动" />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="browse">活动列表</TabsTrigger>
          <TabsTrigger value="mine">我的报名</TabsTrigger>
        </TabsList>
      </Tabs>

      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="h-44 rounded-xl" />)}
        </div>
      ) : !list.length ? (
        <EmptyState title="暂无活动" />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {list.map((a) => (
            <div key={a.id} className="bg-white rounded-xl border border-gray-100 p-5 hover:shadow-md transition-shadow animate-slide-up">
              <div className="flex items-start justify-between">
                <h3 className="font-bold text-gray-900">{a.title}</h3>
                <StatusBadge
                  status={a.status === 'PUBLISHED' ? 'info' : a.status === 'ONGOING' ? 'success' : 'default'}
                  text={a.status === 'PUBLISHED' ? '报名中' : a.status === 'ONGOING' ? '进行中' : a.status === 'ENDED' ? '已结束' : a.status}
                />
              </div>
              {a.description && <p className="mt-1.5 text-sm text-gray-500 line-clamp-2">{a.description}</p>}
              <div className="mt-3 flex flex-wrap gap-3 text-xs text-gray-400">
                {a.location && <span className="flex items-center gap-1"><MapPin className="h-3.5 w-3.5" />{a.location}</span>}
                <span className="flex items-center gap-1"><Clock className="h-3.5 w-3.5" />{formatDate(a.startTime)}</span>
                <span className="flex items-center gap-1"><Users className="h-3.5 w-3.5" />{a.currentParticipants || 0}/{a.maxParticipants}</span>
              </div>
              {tab === 'browse' && a.status === 'PUBLISHED' && !a.signedUp && (
                <div className="mt-4 flex justify-end">
                  <Button size="sm" onClick={() => handleSignup(a.id)}>报名参加</Button>
                </div>
              )}
              {a.signedUp && <div className="mt-3"><StatusBadge status="success" text="已报名" /></div>}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
