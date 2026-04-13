import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import EmptyState from '@/components/shared/EmptyState'
import { Skeleton } from '@/components/ui/skeleton'
import { Star, User } from 'lucide-react'

export default function VolunteerReviews() {
  const { user } = useAuth()
  const [loading, setLoading] = useState(true)
  const [list, setList] = useState<any[]>([])
  const [avgRating, setAvgRating] = useState(0)

  useEffect(() => {
    if (!user?.id) return
    communityService.getVolunteerStats(user.id as number)
      .then((res: any) => {
        const d = res.data
        setAvgRating(d?.avgRating || 0)
        setList(d?.reviews || d?.evaluations || [])
      })
      .catch((err: any) => toast({ title: '加载失败', description: err.message, variant: 'destructive' }))
      .finally(() => setLoading(false))
  }, [user?.id])

  return (
    <div className="page-container">
      <PageHeader title="评价记录" description="查看服务对象对您的评价" />

      {avgRating > 0 && (
        <div className="bg-gradient-to-r from-amber-50 to-orange-50 rounded-xl border border-amber-100 p-5 flex items-center gap-4">
          <div className="w-14 h-14 rounded-full bg-amber-100 flex items-center justify-center">
            <Star className="h-7 w-7 text-amber-500 fill-current" />
          </div>
          <div>
            <p className="text-sm text-amber-700">综合评分</p>
            <p className="text-3xl font-bold text-amber-600">{avgRating.toFixed(1)}</p>
          </div>
        </div>
      )}

      {loading ? (
        <div className="space-y-3">{Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="h-24 rounded-xl" />)}</div>
      ) : !list.length ? (
        <EmptyState title="暂无评价" description="完成更多任务后将获得评价" />
      ) : (
        <div className="space-y-3">
          {list.map((r: any, i: number) => (
            <div key={r.id || i} className="bg-white rounded-xl border border-gray-100 p-5 hover:shadow-sm transition-shadow animate-slide-up">
              <div className="flex items-start justify-between">
                <div className="flex items-center gap-2">
                  <div className="w-8 h-8 rounded-full bg-gray-100 flex items-center justify-center">
                    <User className="h-4 w-4 text-gray-400" />
                  </div>
                  <div>
                    <span className="text-sm font-medium text-gray-900">{r.reviewerName || r.elderName || '匿名用户'}</span>
                    <span className="text-xs text-gray-400 ml-2">{formatDate(r.createdAt)}</span>
                  </div>
                </div>
                <div className="flex items-center gap-0.5">
                  {[1,2,3,4,5].map(n => (
                    <Star key={n} className={`h-3.5 w-3.5 ${n <= (r.rating || 0) ? 'text-amber-500 fill-current' : 'text-gray-200'}`} />
                  ))}
                </div>
              </div>
              {r.content && <p className="mt-2 text-sm text-gray-600">{r.content}</p>}
              {r.taskTitle && <p className="mt-1 text-xs text-gray-400">任务：{r.taskTitle}</p>}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
