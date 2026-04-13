import { useState, useEffect } from 'react'
import { adminService } from '@/services/admin'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs'

interface AuditRow {
  id: number
  userId: number
  username: string
  success: number
  failReason: string
  role: string
  createdAt: string
  [key: string]: unknown
}

export default function AdminAuditLog() {
  const [tab, setTab] = useState('login')
  const [list, setList] = useState<AuditRow[]>([])
  const [loading, setLoading] = useState(true)

  const fetch = async () => {
    setLoading(true)
    try {
      let res: any
      if (tab === 'login') res = await adminService.listLoginAudits({ pageNo: 1, pageSize: 50 })
      else if (tab === 'profile') res = await adminService.listProfileChangeLogs({ pageNo: 1, pageSize: 50 })
      else res = await adminService.listPasswordChangeLogs({ pageNo: 1, pageSize: 50 })
      const data = res.data
      setList(Array.isArray(data) ? data : data?.records || data?.list || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [tab])

  const loginCols: Column<AuditRow>[] = [
    { key: 'username', title: '账号', render: (r) => <span className="font-medium">{r.username}</span> },
    { key: 'role', title: '角色' },
    {
      key: 'success', title: '结果',
      render: (r) => r.success === 1 ? <StatusBadge status="success" text="成功" /> : <StatusBadge status="error" text="失败" />,
    },
    { key: 'failReason', title: '失败原因', render: (r) => <span className="text-sm text-gray-400">{r.failReason || '-'}</span> },
    { key: 'createdAt', title: '时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
  ]

  const profileCols: Column<AuditRow>[] = [
    { key: 'username', title: '用户', render: (r) => <span className="font-medium">{r.username || `UID:${r.userId}`}</span> },
    { key: 'changeType', title: '变更类型' },
    { key: 'oldValue', title: '原值', render: (r) => <span className="text-xs text-gray-400 line-clamp-1">{(r as any).oldValue || '-'}</span> },
    { key: 'newValue', title: '新值', render: (r) => <span className="text-xs text-gray-500 line-clamp-1">{(r as any).newValue || '-'}</span> },
    { key: 'createdAt', title: '时间', render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span> },
  ]

  return (
    <div className="page-container">
      <PageHeader title="审计日志" description="查看登录、资料修改、密码变更记录" />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="login">登录记录</TabsTrigger>
          <TabsTrigger value="profile">资料变更</TabsTrigger>
          <TabsTrigger value="password">密码变更</TabsTrigger>
        </TabsList>
      </Tabs>
      <DataTable
        columns={tab === 'login' ? loginCols : profileCols}
        data={list}
        loading={loading}
        emptyText="暂无记录"
        rowKey={(r) => r.id}
      />
    </div>
  )
}
