import { useState, useEffect } from 'react'
import { adminService } from '@/services/admin'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { CheckCircle2, XCircle } from 'lucide-react'

interface VerifyRow {
  id: number
  userId: number
  username: string
  name: string
  realName: string
  idCardNumber: string
  status: string
  remark: string
  createdAt: string
  [key: string]: unknown
}

export default function AdminVerify() {
  const [list, setList] = useState<VerifyRow[]>([])
  const [loading, setLoading] = useState(true)
  const [statusFilter, setStatusFilter] = useState('pending')
  const [reviewing, setReviewing] = useState<VerifyRow | null>(null)
  const [action, setAction] = useState<'approved' | 'rejected'>('approved')
  const [remark, setRemark] = useState('')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await adminService.listVerifyRequests(statusFilter === 'all' ? undefined : statusFilter)
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [statusFilter])

  const handleReview = async () => {
    if (!reviewing) return
    try {
      await adminService.reviewVerifyRequest(reviewing.id, { status: action, remark })
      toast({ title: action === 'approved' ? '已通过' : '已驳回', variant: 'success' })
      setReviewing(null)
      setRemark('')
      fetch()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const statusMap: Record<string, { s: 'warning' | 'success' | 'error' | 'default'; t: string }> = {
    pending: { s: 'warning', t: '待审核' },
    approved: { s: 'success', t: '已通过' },
    rejected: { s: 'error', t: '已驳回' },
  }

  const columns: Column<VerifyRow>[] = [
    { key: 'name', title: '用户', render: (r) => <span className="font-medium">{r.name || r.username}</span> },
    { key: 'realName', title: '真实姓名' },
    { key: 'idCardNumber', title: '身份证号', render: (r) => <span className="text-xs font-mono">{r.idCardNumber || '-'}</span> },
    {
      key: 'status', title: '状态',
      render: (r) => {
        const m = statusMap[r.status] || { s: 'default' as const, t: r.status }
        return <StatusBadge status={m.s} text={m.t} />
      },
    },
    { key: 'createdAt', title: '申请时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
    {
      key: 'actions', title: '操作', width: '120px',
      render: (r) => r.status === 'pending' ? (
        <div className="flex gap-1">
          <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-emerald-600 gap-1"
            onClick={() => { setReviewing(r); setAction('approved') }}>
            <CheckCircle2 className="h-3.5 w-3.5" /> 通过
          </Button>
          <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-red-500 gap-1"
            onClick={() => { setReviewing(r); setAction('rejected') }}>
            <XCircle className="h-3.5 w-3.5" /> 驳回
          </Button>
        </div>
      ) : <span className="text-xs text-gray-300">-</span>,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="认证审核" description="审核用户实名认证申请" />
      <Select value={statusFilter} onValueChange={setStatusFilter}>
        <SelectTrigger className="w-32 bg-white"><SelectValue /></SelectTrigger>
        <SelectContent>
          <SelectItem value="all">全部</SelectItem>
          <SelectItem value="pending">待审核</SelectItem>
          <SelectItem value="approved">已通过</SelectItem>
          <SelectItem value="rejected">已驳回</SelectItem>
        </SelectContent>
      </Select>
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无认证申请" rowKey={(r) => r.id} />

      <Dialog open={!!reviewing} onOpenChange={(v) => !v && setReviewing(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{action === 'approved' ? '通过认证' : '驳回认证'}</DialogTitle>
          </DialogHeader>
          <div className="space-y-4 py-2">
            <div>
              <Label>用户</Label>
              <p className="text-sm text-gray-700 mt-1">{reviewing?.name} ({reviewing?.realName})</p>
            </div>
            <div>
              <Label>备注</Label>
              <Textarea value={remark} onChange={(e) => setRemark(e.target.value)} placeholder="审核备注（可选）" className="mt-1.5" />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setReviewing(null)}>取消</Button>
            <Button onClick={handleReview} className={action === 'rejected' ? 'bg-red-600 hover:bg-red-700' : ''}>
              {action === 'approved' ? '确认通过' : '确认驳回'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
