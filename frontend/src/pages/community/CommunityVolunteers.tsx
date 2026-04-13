import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import SearchBar from '@/components/shared/SearchBar'
import EmptyState from '@/components/shared/EmptyState'
import { Skeleton } from '@/components/ui/skeleton'
import StatusBadge from '@/components/shared/StatusBadge'
import { Clock, CheckCircle, Star } from 'lucide-react'

interface VolunteerRow {
  id: number; volunteerId: number; name: string; phone: string
  totalHours: number; completedTasks: number; avgRating: number
  [key: string]: unknown
}

export default function CommunityVolunteers() {
  const [list, setList] = useState<VolunteerRow[]>([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')

  useEffect(() => {
    (async () => {
      setLoading(true)
      try {
        const res: any = await communityService.getStatistics({})
        const d = res.data
        setList(Array.isArray(d) ? d : d?.volunteers || d?.list || [])
      } catch (err: any) {
        toast({ title: '加载失败', description: err.message, variant: 'destructive' })
      } finally {
        setLoading(false)
      }
    })()
  }, [])

  const filtered = keyword
    ? list.filter((v) => v.name?.includes(keyword) || String(v.volunteerId)?.includes(keyword))
    : list

  return (
    <div className="page-container">
      <PageHeader title="志愿者管理" description="查看志愿者服务统计和信息" />
      <SearchBar value={keyword} onChange={setKeyword} placeholder="搜索志愿者姓名" className="max-w-xs" />

      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {Array.from({ length: 6 }).map((_, i) => <Skeleton key={i} className="h-32 rounded-xl" />)}
        </div>
      ) : !filtered.length ? (
        <EmptyState title="暂无志愿者数据" />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filtered.map((v) => (
            <div key={v.id || v.volunteerId} className="bg-white rounded-xl border border-gray-100 p-5 hover:shadow-md transition-shadow animate-slide-up">
              <div className="flex items-center gap-3 mb-3">
                <div className="w-10 h-10 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white font-bold">
                  {(v.name || 'V')[0]}
                </div>
                <div>
                  <h4 className="font-bold text-gray-900">{v.name}</h4>
                  {v.phone && <p className="text-xs text-gray-400">{v.phone}</p>}
                </div>
              </div>
              <div className="grid grid-cols-3 gap-2 text-center">
                <div className="bg-gray-50 rounded-lg p-2">
                  <Clock className="h-4 w-4 text-blue-500 mx-auto mb-1" />
                  <p className="text-sm font-bold text-gray-900">{v.totalHours || 0}h</p>
                  <p className="text-[10px] text-gray-400">服务时长</p>
                </div>
                <div className="bg-gray-50 rounded-lg p-2">
                  <CheckCircle className="h-4 w-4 text-green-500 mx-auto mb-1" />
                  <p className="text-sm font-bold text-gray-900">{v.completedTasks || 0}</p>
                  <p className="text-[10px] text-gray-400">完成任务</p>
                </div>
                <div className="bg-gray-50 rounded-lg p-2">
                  <Star className="h-4 w-4 text-amber-500 mx-auto mb-1" />
                  <p className="text-sm font-bold text-gray-900">{v.avgRating || '-'}</p>
                  <p className="text-[10px] text-gray-400">平均评分</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
