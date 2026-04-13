import { useState, useEffect } from 'react'
import { adminService } from '@/services/admin'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'

interface ReportRow {
  id: number
  postId: number
  postTitle: string
  reporterName: string
  reason: string
  status: string
  reviewerRemark: string
  createdAt: string
  [key: string]: unknown
}

export default function AdminForumReports() {
  const [list, setList] = useState<ReportRow[]>([])
  const [loading, setLoading] = useState(true)
  const [reviewing, setReviewing] = useState<ReportRow | null>(null)
  const [remark, setRemark] = useState('')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await adminService.listForumReports()
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleReview = async (status: string) => {
    if (!reviewing) return
    try {
      await adminService.reviewForumReport(reviewing.id, { status, reviewerRemark: remark })
      toast({ title: '处理成功', variant: 'success' })
      setReviewing(null)
      setRemark('')
      fetch()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<ReportRow>[] = [
    { key: 'postTitle', title: '帖子标题', render: (r) => <span className="font-medium text-gray-900 line-clamp-1">{r.postTitle || `帖子#${r.postId}`}</span> },
    { key: 'reporterName', title: '举报人' },
    { key: 'reason', title: '举报原因', render: (r) => <span className="text-sm text-gray-500 line-clamp-2">{r.reason}</span> },
    {
      key: 'status', title: '状态',
      render: (r) => {
        if (r.status === 'pending') return <StatusBadge status="warning" text="待处理" />
        if (r.status === 'processed') return <StatusBadge status="success" text="已处理" />
        if (r.status === 'dismissed') return <StatusBadge status="default" text="已驳回" />
        return <StatusBadge status="default" text={r.status} />
      },
    },
    { key: 'createdAt', title: '举报时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
    {
      key: 'actions', title: '操作', width: '100px',
      render: (r) => r.status === 'pending' ? (
        <Button size="sm" variant="ghost" className="h-7 px-2 text-xs" onClick={() => setReviewing(r)}>处理</Button>
      ) : <span className="text-xs text-gray-300">-</span>,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="举报处理" description="处理论坛帖子举报" />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无举报" rowKey={(r) => r.id} />

      <Dialog open={!!reviewing} onOpenChange={(v) => !v && setReviewing(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>处理举报</DialogTitle></DialogHeader>
          <div className="space-y-3 py-2">
            <div><Label>帖子</Label><p className="text-sm mt-1">{reviewing?.postTitle || `#${reviewing?.postId}`}</p></div>
            <div><Label>举报原因</Label><p className="text-sm mt-1 text-gray-500">{reviewing?.reason}</p></div>
            <div><Label>处理备注</Label><Textarea value={remark} onChange={(e) => setRemark(e.target.value)} placeholder="备注" className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => handleReview('dismissed')}>驳回</Button>
            <Button onClick={() => handleReview('processed')} className="bg-red-600 hover:bg-red-700">确认违规并处理</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
