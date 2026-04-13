import { useState } from 'react'
import { useAuth } from '@/store/auth-context'
import { authService } from '@/services/auth'
import { toast } from '@/hooks/use-toast'
import { ROLE_MAP } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { User, Phone, Shield } from 'lucide-react'

export default function ProfilePage() {
  const { user, refreshProfile } = useAuth()
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState({ name: user?.name || '', phone: user?.phone || '' })
  const [saving, setSaving] = useState(false)

  const handleSave = async () => {
    setSaving(true)
    try {
      await authService.updateProfile(form)
      await refreshProfile()
      toast({ title: '更新成功', variant: 'success' })
      setEditing(false)
    } catch (err: any) {
      toast({ title: '更新失败', description: err.message, variant: 'destructive' })
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="page-container max-w-2xl">
      <PageHeader title="个人中心" description="查看和编辑您的个人信息" />

      <Card className="rounded-2xl border-gray-100 shadow-sm">
        <CardHeader className="pb-4">
          <div className="flex items-center gap-4">
            <div className="w-16 h-16 rounded-full bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center text-white text-2xl font-bold">
              {(user?.name || 'U')[0]}
            </div>
            <div>
              <CardTitle className="text-lg">{String(user?.name || '用户')}</CardTitle>
              <p className="text-sm text-gray-400 mt-0.5">{String(ROLE_MAP[user?.role || ''] || user?.role || '')} · {String(user?.uid || '')}</p>
            </div>
          </div>
        </CardHeader>
        <CardContent className="space-y-5">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="flex items-center gap-3 p-3 rounded-xl bg-gray-50">
              <User className="h-4 w-4 text-gray-400" />
              <div>
                <p className="text-xs text-gray-400">用户名</p>
                <p className="text-sm font-medium">{String(user?.username || '')}</p>
              </div>
            </div>
            <div className="flex items-center gap-3 p-3 rounded-xl bg-gray-50">
              <Phone className="h-4 w-4 text-gray-400" />
              <div>
                <p className="text-xs text-gray-400">手机号</p>
                <p className="text-sm font-medium">{String(user?.phone || '-')}</p>
              </div>
            </div>
            <div className="flex items-center gap-3 p-3 rounded-xl bg-gray-50">
              <Shield className="h-4 w-4 text-gray-400" />
              <div>
                <p className="text-xs text-gray-400">实名认证</p>
                <p className="text-sm font-medium">{(user as any)?.verified === 1 ? '已认证' : '未认证'}</p>
              </div>
            </div>
          </div>

          {editing ? (
            <div className="space-y-4 pt-2 border-t">
              <div><Label>姓名</Label><Input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className="mt-1.5" /></div>
              <div><Label>手机号</Label><Input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} className="mt-1.5" /></div>
              <div className="flex gap-2">
                <Button onClick={handleSave} disabled={saving}>{saving ? '保存中...' : '保存'}</Button>
                <Button variant="outline" onClick={() => setEditing(false)}>取消</Button>
              </div>
            </div>
          ) : (
            <Button variant="outline" onClick={() => { setForm({ name: user?.name || '', phone: user?.phone || '' }); setEditing(true) }}>
              编辑资料
            </Button>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
