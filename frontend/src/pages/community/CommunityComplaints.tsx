import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'

interface ComplaintRow {
  id: number; elderName: string; taskId: number; complaintType: string; content: string
  status: string; handleOpinion: string; createdAt: string
  [key: string]: unknown
}

const statusMap: Record<string, { s: 'warning' | 'success' | 'error' | 'default'; t: string }> = {
  pending: { s: 'warning', t: '待处理' }, handled: { s: 'success', t: '已处理' }, appealed: { s: 'error', t: '申诉中' },
}

export default function CommunityComplaints() {
  const [list, setList] = useState<ComplaintRow[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState('all')
  const [handling, setHandling] = useState<ComplaintRow | null>(null)
  const [opinion, setOpinion] = useState('')
  const [result, setResult] = useState('valid')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listComplaints(filter === 'all' ? undefined : filter)
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [filter])

  const handleSubmit = async () => {
    if (!handling) return
    try {
      await communityService.handleComplaint(handling.id, { result, handleOpinion: opinion })
      toast({ title: '处理成功', variant: 'success' })
      setHandling(null)
      setOpinion('')
      fetch()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<ComplaintRow>[] = [
    { key: 'elderName', title: '投诉人', render: (r) => <span className="font-medium">{r.elderName || `ID:${r.id}`}</span> },
    { key: 'complaintType', title: '类型', render: (r) => <StatusBadge status="info" text={r.complaintType || '-'} /> },
    { key: 'content', title: '内容', render: (r) => <p className="text-sm text-gray-500 line-clamp-2 max-w-xs">{r.content}</p> },
    {
      key: 'status', title: '状态',
      render: (r) => { const m = statusMap[r.status] || { s: 'default' as const, t: r.status }; return <StatusBadge status={m.s} text={m.t} /> },
    },
    { key: 'createdAt', title: '时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
    {
      key: 'actions', title: '操作', width: '80px',
      render: (r) => r.status === 'pending' ? (
        <Button size="sm" variant="ghost" className="h-7 px-2 text-xs" onClick={() => setHandling(r)}>处理</Button>
      ) : null,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="投诉处理" description="处理社区投诉与反馈" />
      <Select value={filter} onValueChange={setFilter}>
        <SelectTrigger className="w-28 bg-white"><SelectValue /></SelectTrigger>
        <SelectContent>
          <SelectItem value="all">全部</SelectItem>
          <SelectItem value="pending">待处理</SelectItem>
          <SelectItem value="handled">已处理</SelectItem>
        </SelectContent>
      </Select>
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无投诉" rowKey={(r) => r.id} />

      <Dialog open={!!handling} onOpenChange={(v) => !v && setHandling(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>处理投诉</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>投诉内容</Label><p className="text-sm mt-1 text-gray-500">{handling?.content}</p></div>
            <div>
              <Label>处理结果</Label>
              <Select value={result} onValueChange={setResult}>
                <SelectTrigger className="mt-1.5"><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="valid">投诉有效</SelectItem>
                  <SelectItem value="invalid">投诉无效</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div><Label>处理意见</Label><Textarea value={opinion} onChange={(e) => setOpinion(e.target.value)} placeholder="处理意见" className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setHandling(null)}>取消</Button>
            <Button onClick={handleSubmit}>确认处理</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
