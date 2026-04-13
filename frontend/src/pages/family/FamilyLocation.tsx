import { useState, useEffect } from 'react'
import { extraService } from '@/services/extra'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import EmptyState from '@/components/shared/EmptyState'
import { Skeleton } from '@/components/ui/skeleton'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { Label } from '@/components/ui/label'
import { MapPin, Clock, Navigation } from 'lucide-react'

interface Track {
  id: number; latitude: number; longitude: number; address: string; recordedAt: string
  [key: string]: unknown
}

export default function FamilyLocation() {
  const [tracks, setTracks] = useState<Track[]>([])
  const [loading, setLoading] = useState(true)
  const [date, setDate] = useState(() => new Date().toISOString().slice(0, 10))
  const [elderId, setElderId] = useState<number | null>(null)

  useEffect(() => {
    (async () => {
      try {
        const res: any = await extraService.listElders()
        const elders = res.data || []
        if (elders.length > 0) setElderId(elders[0].id || elders[0].elderId)
      } catch {}
    })()
  }, [])

  useEffect(() => {
    if (!elderId) { setLoading(false); return }
    setLoading(true)
    extraService.tracks(elderId, date)
      .then((res: any) => setTracks(res.data || []))
      .catch((err: any) => toast({ title: '加载失败', description: err.message, variant: 'destructive' }))
      .finally(() => setLoading(false))
  }, [elderId, date])

  return (
    <div className="page-container">
      <PageHeader title="位置追踪" description="查看绑定长者的位置轨迹" />

      <div className="flex gap-3 items-end">
        <div>
          <Label className="text-xs text-gray-500">日期</Label>
          <Input type="date" value={date} onChange={(e) => setDate(e.target.value)} className="mt-1 w-40" />
        </div>
        <Button variant="outline" size="sm" onClick={() => setDate(new Date().toISOString().slice(0, 10))}>今天</Button>
      </div>

      {loading ? (
        <div className="space-y-3">{Array.from({ length: 5 }).map((_, i) => <Skeleton key={i} className="h-16 rounded-xl" />)}</div>
      ) : !tracks.length ? (
        <EmptyState title="暂无轨迹数据" description={elderId ? `${date} 暂无位置记录` : '请先绑定长者'} />
      ) : (
        <div className="space-y-3">
          <div className="bg-white rounded-xl border border-gray-100 p-5 mb-2">
            <div className="flex items-center gap-3 text-sm text-gray-500">
              <Navigation className="h-4 w-4 text-primary-500" />
              <span>当日共 <strong className="text-gray-900">{tracks.length}</strong> 条轨迹记录</span>
            </div>
          </div>

          {tracks.map((t, i) => (
            <div key={t.id || i} className="bg-white rounded-xl border border-gray-100 p-4 flex items-start gap-4 hover:shadow-sm transition-shadow animate-slide-up">
              <div className="w-8 h-8 rounded-full bg-primary-50 flex items-center justify-center shrink-0">
                <MapPin className="h-4 w-4 text-primary-500" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-gray-900">{t.address || `(${t.latitude}, ${t.longitude})`}</p>
                <div className="flex items-center gap-1 mt-1 text-xs text-gray-400">
                  <Clock className="h-3 w-3" />
                  <span>{formatDate(t.recordedAt)}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
