import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'

interface ApptRow {
  id: number; serviceType: string; appointmentTime: string; status: string
  userName: string; remark: string; rating: number; createdAt: string
  [key: string]: unknown
}

const statusMap: Record<string, { s: 'success' | 'warning' | 'error' | 'info' | 'default'; t: string }> = {
  pending: { s: 'warning', t: '待确认' }, confirmed: { s: 'info', t: '已确认' },
  completed: { s: 'success', t: '已完成' }, cancelled: { s: 'error', t: '已取消' },
}

export default function CommunityAppointments() {
  const [list, setList] = useState<ApptRow[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    communityService.listAppointments()
      .then((res: any) => setList(res.data || []))
      .catch((err: any) => toast({ title: '加载失败', description: err.message, variant: 'destructive' }))
      .finally(() => setLoading(false))
  }, [])

  const columns: Column<ApptRow>[] = [
    { key: 'userName', title: '预约人', render: (r) => <span className="font-medium">{r.userName || '-'}</span> },
    { key: 'serviceType', title: '服务类型', render: (r) => <StatusBadge status="info" text={r.serviceType} /> },
    { key: 'appointmentTime', title: '预约时间', render: (r) => <span className="text-sm">{formatDate(r.appointmentTime)}</span> },
    {
      key: 'status', title: '状态',
      render: (r) => { const m = statusMap[r.status] || { s: 'default' as const, t: r.status }; return <StatusBadge status={m.s} text={m.t} /> },
    },
    { key: 'remark', title: '备注', render: (r) => <span className="text-sm text-gray-400 line-clamp-1">{r.remark || '-'}</span> },
    { key: 'createdAt', title: '创建时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
  ]

  return (
    <div className="page-container">
      <PageHeader title="预约管理" description="查看和管理社区服务预约" />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无预约" rowKey={(r) => r.id} />
    </div>
  )
}
