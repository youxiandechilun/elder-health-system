import { useEffect, useState } from 'react'
import { Skeleton } from '@/components/ui/skeleton'
import { healthService } from '@/services/health'
import { medicationService } from '@/services/medication'
import { toast } from '@/hooks/use-toast'
import { HeartPulse, Droplets, Activity, Pill } from 'lucide-react'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'
import StatusBadge from '@/components/shared/StatusBadge'

export default function ElderDashboard() {
  const [loading, setLoading] = useState(true)
  const [dashboard, setDashboard] = useState<any>(null)
  const [reminders, setReminders] = useState<any[]>([])

  useEffect(() => {
    const load = async () => {
      try {
        const [dashRes, remRes] = await Promise.all([
          healthService.dashboard(),
          medicationService.todayReminders(),
        ])
        setDashboard((dashRes as any).data)
        setReminders((remRes as any).data || [])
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
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {[1, 2, 3, 4].map((i) => <Skeleton key={i} className="h-28 rounded-xl" />)}
        </div>
      </div>
    )
  }

  const bp = dashboard?.latestBp
  const glucose = dashboard?.latestGlucose

  return (
    <div className="page-container">
      <PageHeader title="长者工作台" description="您的健康数据概览" />

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard title="最新血压" value={bp ? `${bp.systolic}/${bp.diastolic}` : '暂无'} icon={HeartPulse} color="red" trend={bp ? 'mmHg' : undefined} />
        <StatCard title="最新血糖" value={glucose ? `${glucose.value}` : '暂无'} icon={Droplets} color="amber" trend={glucose ? 'mmol/L' : undefined} />
        <StatCard title="健康预警" value={dashboard?.alerts?.length || 0} icon={Activity} color={dashboard?.alerts?.length > 0 ? 'red' : 'green'} trend={dashboard?.alerts?.length > 0 ? '条待处理' : '暂无预警'} />
        <StatCard title="今日用药" value={reminders.length} icon={Pill} color="teal" trend={reminders.length > 0 ? '项提醒' : '今日无提醒'} />
      </div>

      {reminders.length > 0 && (
        <div className="bg-white rounded-xl border border-gray-100 p-5">
          <h3 className="font-bold text-gray-900 mb-4">今日用药提醒</h3>
          <div className="space-y-2.5">
            {reminders.map((r: any, i: number) => (
              <div key={i} className="flex items-center justify-between py-2.5 px-3 rounded-lg bg-gray-50/50 hover:bg-gray-50 transition-colors">
                <div>
                  <span className="font-medium text-gray-900">{r.medName || r.name}</span>
                  <span className="text-sm text-gray-400 ml-2">{r.dosage}</span>
                </div>
                <StatusBadge status={r.taken ? 'success' : 'warning'} text={r.taken ? '已服用' : '待服用'} />
              </div>
            ))}
          </div>
        </div>
      )}

      {dashboard?.alerts?.length > 0 && (
        <div className="bg-white rounded-xl border border-gray-100 p-5">
          <h3 className="font-bold text-gray-900 mb-4">健康预警</h3>
          <div className="space-y-2.5">
            {dashboard.alerts.map((a: any) => (
              <div key={a.id} className="flex items-center justify-between py-2.5 px-3 rounded-lg bg-red-50/50">
                <span className="text-sm text-gray-700">{a.alertMessage || a.message}</span>
                <StatusBadge status="error" text={a.status || '待处理'} />
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
