import { useState, useEffect } from 'react'
import { healthService } from '@/services/health'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import StatCard from '@/components/shared/StatCard'
import EmptyState from '@/components/shared/EmptyState'
import { Skeleton } from '@/components/ui/skeleton'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Heart, Droplets, Activity, Scale } from 'lucide-react'

export default function FamilyHealth() {
  const [tab, setTab] = useState('bp')
  const [data, setData] = useState<any[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = async () => {
    setLoading(true)
    try {
      let res: any
      if (tab === 'bp') res = await healthService.listBp()
      else if (tab === 'glucose') res = await healthService.listGlucose()
      else if (tab === 'hr') res = await healthService.listHr()
      else res = await healthService.listBody()
      setData(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [tab])

  const latest = data[0]

  return (
    <div className="page-container">
      <PageHeader title="健康监护" description="远程查看绑定长者的健康数据" />

      {latest && tab === 'bp' && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <StatCard title="收缩压" value={`${latest.systolic || '-'} mmHg`} icon={Heart} color="red" />
          <StatCard title="舒张压" value={`${latest.diastolic || '-'} mmHg`} icon={Heart} color="amber" />
          <StatCard title="心率" value={`${latest.heartRate || '-'} bpm`} icon={Activity} color="blue" />
          <StatCard title="测量时间" value={latest.measureTime ? formatDate(latest.measureTime) : '-'} icon={Activity} color="gray" />
        </div>
      )}

      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="bp">血压</TabsTrigger>
          <TabsTrigger value="glucose">血糖</TabsTrigger>
          <TabsTrigger value="hr">心率</TabsTrigger>
          <TabsTrigger value="body">体征</TabsTrigger>
        </TabsList>
      </Tabs>

      {loading ? (
        <div className="space-y-3">
          {Array.from({ length: 5 }).map((_, i) => <Skeleton key={i} className="h-12 rounded-lg" />)}
        </div>
      ) : !data.length ? (
        <EmptyState title="暂无数据" description="长者还未录入该类型的健康数据" />
      ) : (
        <div className="table-container overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-gray-100 bg-gray-50/60">
                {tab === 'bp' && <><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">收缩压</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">舒张压</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">心率</th></>}
                {tab === 'glucose' && <><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">血糖值</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">类型</th></>}
                {tab === 'hr' && <><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">心率</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">状态</th></>}
                {tab === 'body' && <><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">身高</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">体重</th><th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">BMI</th></>}
                <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500">时间</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {data.map((r: any, i: number) => (
                <tr key={i} className="hover:bg-gray-50/50">
                  {tab === 'bp' && <><td className="px-4 py-3 font-medium">{r.systolic}</td><td className="px-4 py-3">{r.diastolic}</td><td className="px-4 py-3">{r.heartRate || '-'}</td></>}
                  {tab === 'glucose' && <><td className="px-4 py-3 font-medium">{r.glucoseValue} mmol/L</td><td className="px-4 py-3">{r.measureType || '-'}</td></>}
                  {tab === 'hr' && <><td className="px-4 py-3 font-medium">{r.heartRate} bpm</td><td className="px-4 py-3">{r.status || '-'}</td></>}
                  {tab === 'body' && <><td className="px-4 py-3">{r.height} cm</td><td className="px-4 py-3">{r.weight} kg</td><td className="px-4 py-3 font-medium">{r.bmi || '-'}</td></>}
                  <td className="px-4 py-3 text-xs text-gray-400">{formatDate(r.measureTime || r.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
