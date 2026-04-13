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
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Plus } from 'lucide-react'

interface TaskRow {
  id: number; title: string; description: string; serviceType: string; status: string
  volunteerName: string; publisherName: string; address: string; deadline: string; createdAt: string
  [key: string]: unknown
}

const statusMap: Record<string, { s: 'success' | 'warning' | 'error' | 'info' | 'default'; t: string }> = {
  draft: { s: 'default', t: '草稿' }, open: { s: 'info', t: '待接单' }, assigned: { s: 'warning', t: '已指派' },
  in_progress: { s: 'warning', t: '进行中' }, completed: { s: 'success', t: '已完成' },
  confirmed: { s: 'success', t: '已确认' }, cancelled: { s: 'error', t: '已取消' },
}

export default function CommunityTasks() {
  const [list, setList] = useState<TaskRow[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState('all')
  const [showAdd, setShowAdd] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({ title: '', description: '', serviceType: '陪同就医', address: '', deadline: '' })

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listCommunityTasks(filter === 'all' ? undefined : filter)
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [filter])

  const handleCreate = async () => {
    if (!form.title.trim()) { toast({ title: '请填写任务标题', variant: 'destructive' }); return }
    setSubmitting(true)
    try {
      await communityService.createTask(form as any)
      toast({ title: '创建成功', variant: 'success' })
      setShowAdd(false)
      fetch()
    } catch (err: any) {
      toast({ title: '创建失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const handlePublish = async (id: number) => {
    try {
      await communityService.publishTask(id)
      toast({ title: '发布成功', variant: 'success' })
      fetch()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<TaskRow>[] = [
    { key: 'title', title: '任务', render: (r) => <span className="font-medium text-gray-900">{r.title}</span> },
    { key: 'serviceType', title: '类型', render: (r) => <StatusBadge status="info" text={r.serviceType || '-'} /> },
    { key: 'volunteerName', title: '志愿者', render: (r) => <span>{r.volunteerName || '待分配'}</span> },
    {
      key: 'status', title: '状态',
      render: (r) => { const m = statusMap[r.status] || { s: 'default' as const, t: r.status }; return <StatusBadge status={m.s} text={m.t} /> },
    },
    { key: 'deadline', title: '截止时间', render: (r) => <span className="text-xs text-gray-400">{r.deadline ? formatDate(r.deadline) : '-'}</span> },
    {
      key: 'actions', title: '操作', width: '100px',
      render: (r) => r.status === 'draft' ? (
        <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-primary-600" onClick={() => handlePublish(r.id)}>发布</Button>
      ) : null,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="服务任务" description="管理志愿者服务任务" action={<Button onClick={() => setShowAdd(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 创建任务</Button>} />
      <Select value={filter} onValueChange={setFilter}>
        <SelectTrigger className="w-32 bg-white"><SelectValue /></SelectTrigger>
        <SelectContent>
          <SelectItem value="all">全部</SelectItem>
          <SelectItem value="open">待接单</SelectItem>
          <SelectItem value="in_progress">进行中</SelectItem>
          <SelectItem value="completed">已完成</SelectItem>
        </SelectContent>
      </Select>
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无任务" rowKey={(r) => r.id} />

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent>
          <DialogHeader><DialogTitle>创建任务</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>任务标题</Label><Input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="mt-1.5" /></div>
            <div><Label>描述</Label><Textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} className="mt-1.5" /></div>
            <div className="grid grid-cols-2 gap-4">
              <div><Label>服务类型</Label><Input value={form.serviceType} onChange={(e) => setForm({ ...form, serviceType: e.target.value })} className="mt-1.5" /></div>
              <div><Label>截止时间</Label><Input type="datetime-local" value={form.deadline} onChange={(e) => setForm({ ...form, deadline: e.target.value })} className="mt-1.5" /></div>
            </div>
            <div><Label>服务地址</Label><Input value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} className="mt-1.5" /></div>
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
