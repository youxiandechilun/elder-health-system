import { useState, useEffect } from 'react'
import { adminService } from '@/services/admin'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import ConfirmDialog from '@/components/shared/ConfirmDialog'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Plus, Trash2 } from 'lucide-react'

export default function AdminSettings() {
  const [tab, setTab] = useState('words')
  const [words, setWords] = useState<any[]>([])
  const [rules, setRules] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [showAdd, setShowAdd] = useState(false)
  const [newWord, setNewWord] = useState('')
  const [deleteId, setDeleteId] = useState<number | null>(null)

  const fetchWords = async () => {
    setLoading(true)
    try {
      const res: any = await adminService.sensitiveWords()
      setWords(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  const fetchRules = async () => {
    setLoading(true)
    try {
      const res: any = await adminService.alertRules()
      setRules(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (tab === 'words') fetchWords()
    else fetchRules()
  }, [tab])

  const handleAddWord = async () => {
    if (!newWord.trim()) return
    try {
      await adminService.addSensitiveWord({ word: newWord })
      toast({ title: '添加成功', variant: 'success' })
      setShowAdd(false)
      setNewWord('')
      fetchWords()
    } catch (err: any) {
      toast({ title: '添加失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleDeleteWord = async () => {
    if (!deleteId) return
    try {
      await adminService.deleteSensitiveWord(deleteId)
      toast({ title: '删除成功', variant: 'success' })
      setDeleteId(null)
      fetchWords()
    } catch (err: any) {
      toast({ title: '删除失败', description: err.message, variant: 'destructive' })
    }
  }

  const wordCols: Column<any>[] = [
    { key: 'word', title: '敏感词', render: (r: any) => <span className="font-medium text-gray-900">{r.word}</span> },
    { key: 'category', title: '分类', render: (r: any) => <StatusBadge status="info" text={r.category || '默认'} /> },
    {
      key: 'actions', title: '操作', width: '80px',
      render: (r: any) => (
        <Button size="sm" variant="ghost" className="h-7 px-2 text-xs text-red-500 gap-1" onClick={() => setDeleteId(r.id)}>
          <Trash2 className="h-3.5 w-3.5" /> 删除
        </Button>
      ),
    },
  ]

  const ruleCols: Column<any>[] = [
    { key: 'name', title: '规则名称', render: (r: any) => <span className="font-medium text-gray-900">{r.name || r.ruleName}</span> },
    { key: 'metricType', title: '指标', render: (r: any) => <StatusBadge status="info" text={r.metricType || '-'} /> },
    { key: 'threshold', title: '阈值', render: (r: any) => <span className="text-sm">{r.threshold || r.minValue} - {r.maxValue || '-'}</span> },
    {
      key: 'enabled', title: '状态',
      render: (r: any) => r.enabled !== false ? <StatusBadge status="success" text="启用" /> : <StatusBadge status="default" text="停用" />,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="系统设置" description="管理敏感词和健康预警规则" />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="words">敏感词管理</TabsTrigger>
          <TabsTrigger value="rules">预警规则</TabsTrigger>
        </TabsList>
      </Tabs>

      {tab === 'words' && (
        <>
          <div className="flex justify-end">
            <Button onClick={() => setShowAdd(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 添加敏感词</Button>
          </div>
          <DataTable columns={wordCols} data={words} loading={loading} emptyText="暂无敏感词" rowKey={(r: any) => r.id} />
        </>
      )}

      {tab === 'rules' && (
        <DataTable columns={ruleCols} data={rules} loading={loading} emptyText="暂无预警规则" rowKey={(r: any) => r.id} />
      )}

      <Dialog open={showAdd} onOpenChange={setShowAdd}>
        <DialogContent>
          <DialogHeader><DialogTitle>添加敏感词</DialogTitle></DialogHeader>
          <div className="py-2">
            <Label>敏感词</Label>
            <Input value={newWord} onChange={(e) => setNewWord(e.target.value)} placeholder="输入敏感词" className="mt-1.5" />
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAdd(false)}>取消</Button>
            <Button onClick={handleAddWord} disabled={!newWord.trim()}>添加</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <ConfirmDialog open={!!deleteId} title="删除敏感词" description="确定要删除该敏感词吗？" destructive onConfirm={handleDeleteWord} onCancel={() => setDeleteId(null)} />
    </div>
  )
}
