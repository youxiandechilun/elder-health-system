import { useState, useEffect } from 'react'
import { communityService } from '@/services/community'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import SearchBar from '@/components/shared/SearchBar'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'

interface ElderRow {
  id: number
  uid: string
  name: string
  gender: string
  phone: string
  dob: string
  communityName: string
  building: string
  unit: string
  room: string
  verified: number
  [key: string]: unknown
}

export default function CommunityElders() {
  const [list, setList] = useState<ElderRow[]>([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')

  useEffect(() => {
    (async () => {
      setLoading(true)
      try {
        const res: any = await communityService.listElders()
        setList(res.data || [])
      } catch (err: any) {
        toast({ title: '加载失败', description: err.message, variant: 'destructive' })
      } finally {
        setLoading(false)
      }
    })()
  }, [])

  const filtered = keyword
    ? list.filter((e) => e.name?.includes(keyword) || e.phone?.includes(keyword) || e.uid?.includes(keyword))
    : list

  const columns: Column<ElderRow>[] = [
    { key: 'uid', title: '编号', width: '120px', render: (r) => <span className="text-xs font-mono text-gray-400">{r.uid}</span> },
    { key: 'name', title: '姓名', render: (r) => <span className="font-medium text-gray-900">{r.name}</span> },
    { key: 'gender', title: '性别', width: '60px' },
    { key: 'phone', title: '联系电话' },
    {
      key: 'address', title: '住址',
      render: (r) => <span className="text-sm text-gray-500">{[r.communityName, r.building, r.unit, r.room].filter(Boolean).join(' ')}</span>,
    },
    {
      key: 'verified', title: '认证',
      render: (r) => r.verified === 1 ? <StatusBadge status="success" text="已认证" /> : <StatusBadge status="default" text="未认证" />,
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="长者管理" description="查看社区内所有注册长者信息" />
      <SearchBar value={keyword} onChange={setKeyword} placeholder="搜索姓名、手机号或编号" className="max-w-xs" />
      <DataTable columns={columns} data={filtered} loading={loading} emptyText="暂无长者数据" rowKey={(r) => r.id} />
    </div>
  )
}
