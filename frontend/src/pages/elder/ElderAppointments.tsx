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
import ConfirmDialog from '@/components/shared/ConfirmDialog'
import { Plus, Star } from 'lucide-react'

interface ApptRow {
  id: number; serviceType: string; appointmentTime: string; status: string
  remark: string; rating: number; review: string; createdAt: string
  [key: string]: unknown
}

const statusMap: Record<string, { s: 'success' | 'warning' | 'error' | 'info' | 'default'; t: string }> = {
  pending: { s: 'warning', t: '待确认' }, confirmed: { s: 'info', t: '已确认' },
  completed: { s: 'success', t: '已完成' }, cancelled: { s: 'error', t: '已取消' },
}

export default function ElderAppointments() {
  const [list, setList] = useState<ApptRow[]>([])
  const [loading, setLoading] = useState(true)
  const [showAdd, setShowAdd] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({ serviceType: '上门护理', appointmentTime: '', remark: '' })
  const [cancelId, setCancelId] = useState<number | null>(null)
  const [ratingAppt, setRatingAppt] = useState<ApptRow | null>(null)
  const [rating, setRating] = useState(5)
  const [reviewText, setReviewText] = useState('')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await communityService.listAppointments()
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleCreate = async () => {
    if (!form.appointmentTime) { toast({ title: '请选择预约时间', variant: 'destructive' }); return }
    setSubmitting(true)
    try {
      await communityService.createAppointment(form as any)
      toast({ title: '预约成功', variant: 'success' })
      setShowAdd(false)
      setForm({ serviceType: '上门护理', appointmentTime: '', remark: '' })
      fetch()
    } catch (err: any) {
      toast({ title: '预约失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const handleCancel = async () => {
    if (!cancelId) return
    try {
      await communityService.cancelAppointment(cancelId)
      toast({ title: '已取消', variant: 'success' })
      setCancelId(null)
      fetch()
    } catch (err: any) {
      toast({ title: '取消失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleRate = async () => {
    if (!ratingAppt) return
    try {
      await communityService.rateAppointment(ratingAppt.id, rating, reviewText)
      toast({ title: '评价成功', variant: 'success' })
      setRatingAppt(null)
      setReviewText('')
      fetch()
    } catch (err: any) {
      toast({ title: '评价失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<ApptRow>[] = [
    { key: 'serviceType', title: '服务类型', render: (r) => <StatusBadge status="info" text={r.serviceType} /> },
    { key: 'appointmentTime', title: '预约时间', render: (r) => <span className="text-sm">{formatDate(r.appointmentTime)}</span> },
    {
      key: 'status', title: '状态',
      render: (r) => { const m = statusMap[r.status] || { s: 'default' as const, t: r.status }; return <StatusBadge status={m.s} text={m.t} /> },
    },
    { key: 'rating', title: '评分', render: (r) => r.rating ? <span className="flex items-center gap-1 text-amber-500"><Star className="h-3.5 w-3.5 fill-current" />{r.rating}</span> : <span className="text-xs text-gray-300">-</span> },
    { key: 'remark', title: '备注', render: (r) => <span className="text-sm text-gray-400 line-clamp-1">{r.remark || '-'}</span> },
    {
      key: 'actions', title: '操作', width: '140px',
      render: (r) => (
        <div className="flex gap-1">
          {r.status === 'pending' && <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-red-500" onClick={() => setCancelId(r.id)}>取消</Button>}
          {r.status === 'completed' && !r.rating && <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-amber-600" onClick={() => setRatingAppt(r)}>评价</Button>}
        </div>
      ),
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="服务预约" description="预约社区便民服务" action={<Button onClick={() => setShowAdd(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 新建预约</Button>} />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无预约" rowKey={(r) => r.id} />

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent>
          <DialogHeader><DialogTitle>新建预约</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div>
              <Label>服务类型</Label>
              <Select value={form.serviceType} onValueChange={(v) => setForm({ ...form, serviceType: v })}>
                <SelectTrigger className="mt-1.5"><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="上门护理">上门护理</SelectItem>
                  <SelectItem value="家政服务">家政服务</SelectItem>
                  <SelectItem value="陪同就医">陪同就医</SelectItem>
                  <SelectItem value="代办事务">代办事务</SelectItem>
                  <SelectItem value="心理咨询">心理咨询</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div><Label>预约时间</Label><Input type="datetime-local" value={form.appointmentTime} onChange={(e) => setForm({ ...form, appointmentTime: e.target.value })} className="mt-1.5" /></div>
            <div><Label>备注</Label><Textarea value={form.remark} onChange={(e) => setForm({ ...form, remark: e.target.value })} placeholder="备注说明（可选）" className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAdd(false)}>取消</Button>
            <Button onClick={handleCreate} disabled={submitting}>{submitting ? '提交中...' : '提交预约'}</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog open={!!cancelId} title="取消预约" description="确定要取消该预约吗？" destructive onConfirm={handleCancel} onCancel={() => setCancelId(null)} />

      <Dialog open={!!ratingAppt} onOpenChange={(v) => !v && setRatingAppt(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>服务评价</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div>
              <Label>评分</Label>
              <div className="flex gap-1 mt-1.5">{[1,2,3,4,5].map(n => <button key={n} onClick={() => setRating(n)} className={`p-1 ${n <= rating ? 'text-amber-500' : 'text-gray-200'}`}><Star className="h-6 w-6 fill-current" /></button>)}</div>
            </div>
            <div><Label>评价</Label><Textarea value={reviewText} onChange={(e) => setReviewText(e.target.value)} placeholder="写下您的评价..." className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setRatingAppt(null)}>取消</Button>
            <Button onClick={handleRate}>提交评价</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
