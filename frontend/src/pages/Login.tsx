import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { HeartPulse, Eye, EyeOff } from 'lucide-react'

export default function Login() {
  const [isLogin, setIsLogin] = useState(true)
  const [showPwd, setShowPwd] = useState(false)
  const [showPwd2, setShowPwd2] = useState(false)
  const { login, register, loading } = useAuth()
  const navigate = useNavigate()

  // Login form state
  const [loginForm, setLoginForm] = useState({ username: '', password: '' })
  const [loginErrors, setLoginErrors] = useState<Record<string, string>>({})

  // Register form state
  const [regForm, setRegForm] = useState({ name: '', phone: '', password: '', confirmPassword: '', role: '' })
  const [regErrors, setRegErrors] = useState<Record<string, string>>({})

  const validateLogin = () => {
    const errors: Record<string, string> = {}
    if (!loginForm.username.trim()) errors.username = '请输入用户名或手机号'
    if (!loginForm.password) errors.password = '请输入密码'
    setLoginErrors(errors)
    return Object.keys(errors).length === 0
  }

  const validateRegister = () => {
    const errors: Record<string, string> = {}
    if (!regForm.name.trim()) errors.name = '请输入用户名'
    if (!regForm.phone.trim()) errors.phone = '请输入手机号'
    else if (!/^1\d{10}$/.test(regForm.phone)) errors.phone = '手机号格式不正确'
    if (!regForm.password) errors.password = '请输入密码'
    else if (regForm.password.length < 6) errors.password = '密码至少6位'
    if (regForm.password !== regForm.confirmPassword) errors.confirmPassword = '两次密码不一致'
    if (!regForm.role) errors.role = '请选择角色'
    setRegErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!validateLogin()) return
    try {
      const route = await login(loginForm.username, loginForm.password)
      toast({ title: '登录成功', variant: 'success' })
      navigate(route)
    } catch (err: any) {
      toast({ title: '登录失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!validateRegister()) return
    try {
      await register({ name: regForm.name, phone: regForm.phone, password: regForm.password, role: regForm.role })
      toast({ title: '注册成功，请登录', variant: 'success' })
      setIsLogin(true)
    } catch (err: any) {
      toast({ title: '注册失败', description: err.message, variant: 'destructive' })
    }
  }

  return (
    <div className="min-h-screen flex">
      {/* Left brand area */}
      <div className="hidden lg:flex lg:w-5/12 bg-gradient-to-br from-primary-700 via-primary-800 to-primary-900 text-white flex-col justify-center px-12 relative overflow-hidden">
        <div className="absolute top-0 right-0 w-96 h-96 bg-primary-600/20 rounded-full -translate-y-1/2 translate-x-1/2 blur-3xl" />
        <div className="absolute bottom-0 left-0 w-72 h-72 bg-emerald-500/10 rounded-full translate-y-1/2 -translate-x-1/2 blur-3xl" />
        <div className="relative">
          <div className="flex items-center gap-3 mb-8">
            <div className="w-10 h-10 rounded-xl bg-white/15 backdrop-blur-sm flex items-center justify-center">
              <HeartPulse className="h-5 w-5" />
            </div>
            <span className="text-xl font-bold">养老社区综合服务平台</span>
          </div>
          <h2 className="text-3xl font-bold leading-snug">
            数字化智慧养老
            <br />
            <span className="text-primary-200">温暖每一天</span>
          </h2>
          <p className="mt-5 text-primary-200/80 leading-relaxed">
            面向养老社区的多角色协同管理平台，覆盖健康监测、社区服务、志愿协同、亲情互动等核心场景
          </p>
          <div className="mt-10 space-y-3.5">
            {['六维健康数据监测与智能预警', '社区通知、活动、服务一站式管理', '志愿者任务全流程数字化协同', '亲属远程关怀与家人留言互动', '五端工作台覆盖全场景'].map((t) => (
              <div key={t} className="flex items-center gap-3 text-sm text-primary-100/90">
                <div className="w-5 h-5 rounded-full bg-white/10 flex items-center justify-center shrink-0">
                  <div className="w-1.5 h-1.5 rounded-full bg-emerald-400" />
                </div>
                {t}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Right form area */}
      <div className="flex-1 flex items-center justify-center px-6 py-12 bg-gray-50">
        <div className="w-full max-w-md">
          {/* Mobile brand */}
          <div className="lg:hidden flex items-center gap-2 mb-8 justify-center">
            <HeartPulse className="h-6 w-6 text-primary-600" />
            <span className="text-xl font-bold text-primary-700">养老社区综合服务平台</span>
          </div>

          <div className="bg-white rounded-2xl border border-gray-100 shadow-lg shadow-gray-200/50 p-8">
            <h2 className="text-xl font-bold text-gray-900 text-center">
              {isLogin ? '欢迎回来' : '创建账户'}
            </h2>
            <p className="mt-1.5 text-sm text-gray-400 text-center">
              {isLogin ? '登录您的账户以继续使用平台' : '注册新账户，开始使用平台服务'}
            </p>

            {isLogin ? (
              <form onSubmit={handleLogin} className="mt-6 space-y-4">
                <div>
                  <Label htmlFor="username">用户名 / 手机号</Label>
                  <Input
                    id="username"
                    className="mt-1.5"
                    placeholder="请输入用户名或手机号"
                    value={loginForm.username}
                    onChange={(e) => setLoginForm({ ...loginForm, username: e.target.value })}
                  />
                  {loginErrors.username && <p className="text-xs text-red-500 mt-1">{loginErrors.username}</p>}
                </div>
                <div>
                  <Label htmlFor="password">密码</Label>
                  <div className="relative mt-1.5">
                    <Input
                      id="password"
                      type={showPwd ? 'text' : 'password'}
                      placeholder="请输入密码"
                      value={loginForm.password}
                      onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
                    />
                    <button type="button" onClick={() => setShowPwd(!showPwd)} className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                      {showPwd ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                    </button>
                  </div>
                  {loginErrors.password && <p className="text-xs text-red-500 mt-1">{loginErrors.password}</p>}
                </div>
                <Button type="submit" className="w-full" disabled={loading}>
                  {loading ? '登录中...' : '登录'}
                </Button>
              </form>
            ) : (
              <form onSubmit={handleRegister} className="mt-6 space-y-4">
                <div>
                  <Label htmlFor="regName">用户名</Label>
                  <Input id="regName" className="mt-1.5" placeholder="请输入用户名" value={regForm.name} onChange={(e) => setRegForm({ ...regForm, name: e.target.value })} />
                  {regErrors.name && <p className="text-xs text-red-500 mt-1">{regErrors.name}</p>}
                </div>
                <div>
                  <Label htmlFor="regPhone">手机号</Label>
                  <Input id="regPhone" className="mt-1.5" placeholder="请输入手机号" value={regForm.phone} onChange={(e) => setRegForm({ ...regForm, phone: e.target.value })} />
                  {regErrors.phone && <p className="text-xs text-red-500 mt-1">{regErrors.phone}</p>}
                </div>
                <div>
                  <Label htmlFor="regPwd">密码</Label>
                  <div className="relative mt-1.5">
                    <Input id="regPwd" type={showPwd ? 'text' : 'password'} placeholder="至少6位" value={regForm.password} onChange={(e) => setRegForm({ ...regForm, password: e.target.value })} />
                    <button type="button" onClick={() => setShowPwd(!showPwd)} className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                      {showPwd ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                    </button>
                  </div>
                  {regErrors.password && <p className="text-xs text-red-500 mt-1">{regErrors.password}</p>}
                </div>
                <div>
                  <Label htmlFor="regPwd2">确认密码</Label>
                  <div className="relative mt-1.5">
                    <Input id="regPwd2" type={showPwd2 ? 'text' : 'password'} placeholder="再次输入密码" value={regForm.confirmPassword} onChange={(e) => setRegForm({ ...regForm, confirmPassword: e.target.value })} />
                    <button type="button" onClick={() => setShowPwd2(!showPwd2)} className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                      {showPwd2 ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                    </button>
                  </div>
                  {regErrors.confirmPassword && <p className="text-xs text-red-500 mt-1">{regErrors.confirmPassword}</p>}
                </div>
                <div>
                  <Label>角色</Label>
                  <Select value={regForm.role} onValueChange={(val) => setRegForm({ ...regForm, role: val })}>
                    <SelectTrigger className="mt-1.5"><SelectValue placeholder="请选择角色" /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="elder">长者</SelectItem>
                      <SelectItem value="family">亲属</SelectItem>
                      <SelectItem value="community">社区工作人员</SelectItem>
                      <SelectItem value="volunteer">志愿者</SelectItem>
                    </SelectContent>
                  </Select>
                  {regErrors.role && <p className="text-xs text-red-500 mt-1">{regErrors.role}</p>}
                </div>
                <Button type="submit" className="w-full" disabled={loading}>
                  {loading ? '注册中...' : '注册'}
                </Button>
              </form>
            )}

            <div className="mt-4 text-center">
              <button
                type="button"
                onClick={() => { setIsLogin(!isLogin); setLoginErrors({}); setRegErrors({}) }}
                className="text-sm text-primary-600 hover:text-primary-700"
              >
                {isLogin ? '没有账户？立即注册' : '已有账户？立即登录'}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
