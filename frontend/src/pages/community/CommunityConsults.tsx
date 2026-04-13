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

interface ConsultRow {
  id: number; question: string; reply: string; userName: string
  status: string; createdAt: string
  [key: string]: unknown
}

export default function CommunityConsults() {
  const [list, setList] = useState<ConsultRow[]>([])
  const [loading, setLoading] = useState(true)
  const [replying, setReplying] = useState<ConsultRow | null>(null)
  const [replyText, setReplyText] = useState('')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listConsults()
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleReply = async () => {
    if (!replying || !replyText.trim()) return
    try {
      await communityService.replyConsult(replying.id, replyText)
      toast({ title: '回复成功', variant: 'success' })
      setReplying(null)
      setReplyText('')
      fetch()
    } catch (err: any) {
      toast({ title: '回复失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<ConsultRow>[] = [
    { key: 'userName', title: '咨询人', render: (r) => <span className="font-medium">{r.userName || '-'}</span> },
    { key: 'question', title: '咨询内容', render: (r) => <p className="text-sm text-gray-600 line-clamp-2 max-w-xs">{r.question}</p> },
    {
      key: 'status', title: '状态',
      render: (r) => r.reply ? <StatusBadge status="success" text="已回复" /> : <StatusBadge status="warning" text="待回复" />,
    },
    { key: 'reply', title: '回复', render: (r) => <p className="text-sm text-gray-400 line-clamp-1 max-w-xs">{r.reply || '-'}</p> },
    { key: 'createdAt', title: '时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
    {
      key: 'actions', title: '操作', width: '80px',
      render: (r) => !r.reply ? (
        <Button size="sm" variant="ghost" className="h-7 px-2 text-xs" onClick={() => { setReplying(r); setReplyText('') }}>回复</Button>
      ) : null,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="咨询回复" description="回复长者和家属的健康咨询" />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无咨询" rowKey={(r) => r.id} />

      <Dialog open={!!replying} onOpenChange={(v) => !v && setReplying(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>回复咨询</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>问题</Label><p className="text-sm mt-1 text-gray-600 bg-gray-50 p-3 rounded-lg">{replying?.question}</p></div>
            <div><Label>回复内容</Label><Textarea value={replyText} onChange={(e) => setReplyText(e.target.value)} placeholder="输入回复内容..." rows={4} className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setReplying(null)}>取消</Button>
            <Button onClick={handleReply} disabled={!replyText.trim()}>提交回复</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
