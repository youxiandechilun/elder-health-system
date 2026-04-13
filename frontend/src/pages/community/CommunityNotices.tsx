import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Plus } from 'lucide-react'

interface NoticeRow {
  id: number
  title: string
  content: string
  publisherName: string
  createdAt: string
  [key: string]: unknown
}

export default function CommunityNotices() {
  const [list, setList] = useState<NoticeRow[]>([])
  const [loading, setLoading] = useState(true)
  const [showAdd, setShowAdd] = useState(false)
  const [form, setForm] = useState({ title: '', content: '' })
  const [submitting, setSubmitting] = useState(false)

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listNotices()
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleCreate = async () => {
    if (!form.title.trim() || !form.content.trim()) {
      toast({ title: '请填写完整信息', variant: 'destructive' })
      return
    }
    setSubmitting(true)
    try {
      await communityService.createNotice(form)
      toast({ title: '发布成功', variant: 'success' })
      setShowAdd(false)
      setForm({ title: '', content: '' })
      fetch()
    } catch (err: any) {
      toast({ title: '发布失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const columns: Column<NoticeRow>[] = [
    { key: 'title', title: '标题', render: (r) => <span className="font-medium text-gray-900">{r.title}</span> },
    { key: 'content', title: '内容', render: (r) => <p className="text-sm text-gray-500 line-clamp-2 max-w-xs">{r.content}</p> },
    { key: 'publisherName', title: '发布人' },
    { key: 'createdAt', title: '发布时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
  ]

  return (
    <div className="page-container">
      <PageHeader
        title="通知管理"
        description="发布和管理社区通知"
        action={
          <Button onClick={() => setShowAdd(true)} className="gap-1.5">
            <Plus className="h-4 w-4" /> 发布通知
          </Button>
        }
      />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无通知" rowKey={(r) => r.id} />

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent>
          <DialogHeader><DialogTitle>发布通知</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div>
              <Label>标题</Label>
              <Input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="通知标题" className="mt-1.5" />
            </div>
            <div>
              <Label>内容</Label>
              <Textarea value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} placeholder="通知内容" rows={5} className="mt-1.5" />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAdd(false)}>取消</Button>
            <Button onClick={handleCreate} disabled={submitting}>{submitting ? '发布中...' : '发布'}</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
