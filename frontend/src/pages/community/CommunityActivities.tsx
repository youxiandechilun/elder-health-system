import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Plus, Send, XCircle } from 'lucide-react'

interface ActivityRow {
  id: number
  title: string
  description: string
  location: string
  startTime: string
  endTime: string
  maxParticipants: number
  currentParticipants: number
  status: string
  createdAt: string
  [key: string]: unknown
}

export default function CommunityActivities() {
  const [list, setList] = useState<ActivityRow[]>([])
  const [loading, setLoading] = useState(true)
  const [showAdd, setShowAdd] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({ title: '', description: '', location: '', maxParticipants: 50, startTime: '', endTime: '' })

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listActivities({ pageNo: 1, pageSize: 50 })
      const data = res.data
      setList(Array.isArray(data) ? data : data?.records || data?.list || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleCreate = async () => {
    if (!form.title.trim()) { toast({ title: '请填写活动标题', variant: 'destructive' }); return }
    setSubmitting(true)
    try {
      await communityService.createActivity(form as any)
      toast({ title: '创建成功', variant: 'success' })
      setShowAdd(false)
      setForm({ title: '', description: '', location: '', maxParticipants: 50, startTime: '', endTime: '' })
      fetch()
    } catch (err: any) {
      toast({ title: '创建失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const handlePublish = async (id: number) => {
    try {
      await communityService.publishActivity(id)
      toast({ title: '发布成功', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '发布失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleCancel = async (id: number) => {
    try {
      await communityService.cancelActivity(id, '管理员取消')
      toast({ title: '已取消', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '取消失败', description: err.message, variant: 'destructive' })
    }
  }

  const statusStyle: Record<string, { s: 'success' | 'warning' | 'error' | 'info' | 'default'; t: string }> = {
    DRAFT: { s: 'default', t: '草稿' },
    PUBLISHED: { s: 'info', t: '已发布' },
    ONGOING: { s: 'success', t: '进行中' },
    ENDED: { s: 'default', t: '已结束' },
    CANCELLED: { s: 'error', t: '已取消' },
  }

  const columns: Column<ActivityRow>[] = [
    { key: 'title', title: '活动名称', render: (r) => <span className="font-medium text-gray-900">{r.title}</span> },
    { key: 'location', title: '地点' },
    { key: 'startTime', title: '开始时间', render: (r) => <span className="text-xs text-gray-500">{formatDate(r.startTime)}</span> },
    {
      key: 'participants', title: '报名',
      render: (r) => <span className="text-sm">{r.currentParticipants || 0}/{r.maxParticipants || '-'}</span>,
    },
    {
      key: 'status', title: '状态',
      render: (r) => {
        const m = statusStyle[r.status] || { s: 'default' as const, t: r.status }
        return <StatusBadge status={m.s} text={m.t} />
      },
    },
    {
      key: 'actions', title: '操作', width: '150px',
      render: (r) => (
        <div className="flex gap-1">
          {r.status === 'DRAFT' && (
            <Button size="sm" variant="ghost" className="h-7 px-2 text-xs gap-1 text-primary-600" onClick={() => handlePublish(r.id)}>
              <Send className="h-3.5 w-3.5" /> 发布
            </Button>
          )}
          {['DRAFT', 'PUBLISHED'].includes(r.status) && (
            <Button size="sm" variant="ghost" className="h-7 px-2 text-xs gap-1 text-red-500" onClick={() => handleCancel(r.id)}>
              <XCircle className="h-3.5 w-3.5" /> 取消
            </Button>
          )}
        </div>
      ),
    },
  ]

  return (
    <div className="page-container">
      <PageHeader
        title="活动管理"
        description="创建和管理社区活动"
        action={<Button onClick={() => setShowAdd(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 创建活动</Button>}
      />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无活动" rowKey={(r) => r.id} />

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent className="sm:max-w-lg">
          <DialogHeader><DialogTitle>创建活动</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>活动名称</Label><Input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="活动名称" className="mt-1.5" /></div>
            <div><Label>活动描述</Label><Textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="活动描述" className="mt-1.5" /></div>
            <div className="grid grid-cols-2 gap-4">
              <div><Label>地点</Label><Input value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} placeholder="活动地点" className="mt-1.5" /></div>
              <div><Label>人数上限</Label><Input type="number" value={form.maxParticipants} onChange={(e) => setForm({ ...form, maxParticipants: Number(e.target.value) })} className="mt-1.5" /></div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div><Label>开始时间</Label><Input type="datetime-local" value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} className="mt-1.5" /></div>
              <div><Label>结束时间</Label><Input type="datetime-local" value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} className="mt-1.5" /></div>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAdd(false)}>取消</Button>
            <Button onClick={handleCreate} disabled={submitting}>{submitting ? '创建中...' : '创建'}</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
