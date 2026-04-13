import { useState, useEffect, useCallback } from 'react'
import { adminService } from '@/services/admin'
import { toast } from '@/hooks/use-toast'
import { ROLE_MAP, formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import SearchBar from '@/components/shared/SearchBar'
import DataTable, { type Column } from '@/components/shared/DataTable'
import StatusBadge from '@/components/shared/StatusBadge'
import ConfirmDialog from '@/components/shared/ConfirmDialog'
import { Button } from '@/components/ui/button'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Shield, ShieldOff, UserCheck, UserX } from 'lucide-react'

interface UserRow {
  id: number
  uid: string
  username: string
  name: string
  phone: string
  role: string
  verified: number
  status: number
  createdAt: string
  [key: string]: unknown
}

export default function AdminUsers() {
  const [users, setUsers] = useState<UserRow[]>([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')
  const [roleFilter, setRoleFilter] = useState('all')
  const [confirm, setConfirm] = useState<{ open: boolean; title: string; desc: string; action: () => void }>({ open: false, title: '', desc: '', action: () => {} })

  const fetchUsers = useCallback(async () => {
    setLoading(true)
    try {
      const res: any = await adminService.listUsers(
        roleFilter === 'all' ? undefined : roleFilter,
        keyword || undefined,
      )
      setUsers(res.data || [])
    } catch (err: any) {
      toast({ title: '加载用户失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }, [roleFilter, keyword])

  useEffect(() => { fetchUsers() }, [fetchUsers])

  const handleFreeze = (user: UserRow) => {
    const isFrozen = user.status !== 1
    setConfirm({
      open: true,
      title: isFrozen ? '解冻用户' : '冻结用户',
      desc: `确定要${isFrozen ? '解冻' : '冻结'}用户「${user.name}」吗？`,
      action: async () => {
        try {
          await adminService.freezeUser(user.id)
          toast({ title: isFrozen ? '已解冻' : '已冻结', variant: 'success' })
          fetchUsers()
        } catch (err: any) {
          toast({ title: '操作失败', description: err.message, variant: 'destructive' })
        }
        setConfirm(prev => ({ ...prev, open: false }))
      },
    })
  }

  const handleVerify = async (user: UserRow, verified: number) => {
    try {
      await adminService.verifyUser(user.id, verified)
      toast({ title: verified === 1 ? '已通过认证' : '已取消认证', variant: 'success' })
      fetchUsers()
    } catch (err: any) {
      toast({ title: '操作失败', description: err.message, variant: 'destructive' })
    }
  }

  const columns: Column<UserRow>[] = [
    { key: 'uid', title: '编号', width: '120px' },
    { key: 'name', title: '姓名', render: (r) => <span className="font-medium text-gray-900">{r.name}</span> },
    { key: 'username', title: '账号' },
    { key: 'phone', title: '手机号' },
    {
      key: 'role', title: '角色',
      render: (r) => (
        <StatusBadge status="info" text={ROLE_MAP[r.role] || r.role} />
      ),
    },
    {
      key: 'verified', title: '认证',
      render: (r) => r.verified === 1
        ? <StatusBadge status="success" text="已认证" />
        : <StatusBadge status="default" text="未认证" />,
    },
    {
      key: 'status', title: '状态',
      render: (r) => r.status === 1
        ? <StatusBadge status="success" text="正常" />
        : <StatusBadge status="error" text="冻结" />,
    },
    {
      key: 'createdAt', title: '注册时间',
      render: (r) => <span className="text-xs text-gray-400">{formatDate(r.createdAt)}</span>,
    },
    {
      key: 'actions', title: '操作', width: '180px',
      render: (r) => (
        <div className="flex items-center gap-1.5">
          <Button
            variant="ghost" size="sm"
            className="h-7 px-2 text-xs gap-1"
            onClick={() => handleFreeze(r)}
          >
            {r.status === 1 ? <ShieldOff className="h-3.5 w-3.5" /> : <Shield className="h-3.5 w-3.5" />}
            {r.status === 1 ? '冻结' : '解冻'}
          </Button>
          {r.verified !== 1 ? (
            <Button
              variant="ghost" size="sm"
              className="h-7 px-2 text-xs gap-1 text-primary-600"
              onClick={() => handleVerify(r, 1)}
            >
              <UserCheck className="h-3.5 w-3.5" /> 认证
            </Button>
          ) : (
            <Button
              variant="ghost" size="sm"
              className="h-7 px-2 text-xs gap-1 text-gray-400"
              onClick={() => handleVerify(r, 0)}
            >
              <UserX className="h-3.5 w-3.5" /> 取消
            </Button>
          )}
        </div>
      ),
    },
  ]

  return (
    <div className="page-container">
      <PageHeader title="用户管理" description="管理平台全部用户，支持冻结、解冻和认证操作" />

      <div className="flex flex-col sm:flex-row gap-3">
        <SearchBar value={keyword} onChange={setKeyword} placeholder="搜索姓名或手机号" className="flex-1 max-w-xs" />
        <Select value={roleFilter} onValueChange={setRoleFilter}>
          <SelectTrigger className="w-36 bg-white">
            <SelectValue placeholder="角色筛选" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">全部角色</SelectItem>
            <SelectItem value="elder">长者</SelectItem>
            <SelectItem value="family">亲属</SelectItem>
            <SelectItem value="community">社区工作人员</SelectItem>
            <SelectItem value="volunteer">志愿者</SelectItem>
            <SelectItem value="admin">管理员</SelectItem>
          </SelectContent>
        </Select>
      </div>

      <DataTable
        columns={columns}
        data={users}
        loading={loading}
        emptyText="暂无用户"
        rowKey={(r) => r.id}
      />

      <ConfirmDialog
        open={confirm.open}
        title={confirm.title}
        description={confirm.desc}
        destructive
        onConfirm={confirm.action}
        onCancel={() => setConfirm(prev => ({ ...prev, open: false }))}
      />
    </div>
  )
}
