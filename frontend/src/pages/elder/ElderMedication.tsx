import { useState, useEffect } from 'react'
import { medicationService } from '@/services/medication'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Plus } from 'lucide-react'

interface MedRow {
  id: number; name: string; dosage: string; frequency: string; startDate: string
  endDate: string; reminder: boolean; note: string
  [key: string]: unknown
}

export default function ElderMedication() {
  const [list, setList] = useState<MedRow[]>([])
  const [loading, setLoading] = useState(true)
  const [showAdd, setShowAdd] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [form, setForm] = useState({ name: '', dosage: '', frequency: '每日一次', startDate: '', endDate: '', note: '' })

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await medicationService.list()
      setList(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleCreate = async () => {
    if (!form.name.trim()) { toast({ title: '请输入药品名称', variant: 'destructive' }); return }
    setSubmitting(true)
    try {
      await medicationService.add(form as any)
      toast({ title: '添加成功', variant: 'success' })
      setShowAdd(false)
      setForm({ name: '', dosage: '', frequency: '每日一次', startDate: '', endDate: '', note: '' })
      fetch()
    } catch (err: any) {
      toast({ title: '添加失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const columns: Column<MedRow>[] = [
    { key: 'name', title: '药品名称', render: (r) => <span className="font-medium text-gray-900">{r.name}</span> },
    { key: 'dosage', title: '剂量' },
    { key: 'frequency', title: '频率', render: (r) => <StatusBadge status="info" text={r.frequency || '-'} /> },
    { key: 'startDate', title: '开始日期', render: (r) => <span className="text-xs text-gray-400">{r.startDate || '-'}</span> },
    { key: 'endDate', title: '结束日期', render: (r) => <span className="text-xs text-gray-400">{r.endDate || '持续'}</span> },
    { key: 'note', title: '备注', render: (r) => <span className="text-sm text-gray-400">{r.note || '-'}</span> },
  ]

  return (
    <div className="page-container">
      <PageHeader title="用药管理" description="记录和管理日常用药信息" action={<Button onClick={() => setShowAdd(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 添加药品</Button>} />
      <DataTable columns={columns} data={list} loading={loading} emptyText="暂无用药记录" rowKey={(r) => r.id} />

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent>
          <DialogHeader><DialogTitle>添加药品</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>药品名称</Label><Input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className="mt-1.5" /></div>
            <div className="grid grid-cols-2 gap-4">
              <div><Label>剂量</Label><Input value={form.dosage} onChange={(e) => setForm({ ...form, dosage: e.target.value })} placeholder="如：1片" className="mt-1.5" /></div>
              <div><Label>频率</Label><Input value={form.frequency} onChange={(e) => setForm({ ...form, frequency: e.target.value })} className="mt-1.5" /></div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div><Label>开始日期</Label><Input type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} className="mt-1.5" /></div>
              <div><Label>结束日期</Label><Input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} className="mt-1.5" /></div>
            </div>
            <div><Label>备注</Label><Input value={form.note} onChange={(e) => setForm({ ...form, note: e.target.value })} className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAdd(false)}>取消</Button>
            <Button onClick={handleCreate} disabled={submitting}>{submitting ? '添加中...' : '添加'}</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  )
}
