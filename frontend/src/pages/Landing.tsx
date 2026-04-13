import { useNavigate } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import {
  HeartPulse, Users, Shield, Calendar,
  MessageCircle, ClipboardCheck, ArrowRight,
  Activity, UserCheck, Bell,
} from 'lucide-react'

const features = [
  { icon: HeartPulse, title: '健康监测', desc: '血压、血糖、心率、体重、睡眠、运动六维数据全面追踪，智能预警及时守护长者健康', color: 'bg-rose-50 text-rose-500' },
  { icon: Calendar, title: '社区服务', desc: '通知发布、活动组织、便民预约、医生咨询，一站式社区综合服务管理', color: 'bg-amber-50 text-amber-500' },
  { icon: ClipboardCheck, title: '志愿协同', desc: '任务发布、智能派单、实时签到、服务评价，志愿者服务全流程数字化管理', color: 'bg-emerald-50 text-emerald-500' },
  { icon: MessageCircle, title: '亲情互动', desc: '家人留言、健康共享、地址授权、SOS紧急呼叫，让关爱跨越距离', color: 'bg-sky-50 text-sky-500' },
  { icon: Users, title: '多角色协同', desc: '长者、亲属、社区工作人员、志愿者、管理员五端协同，高效运转', color: 'bg-violet-50 text-violet-500' },
  { icon: Shield, title: '安全管控', desc: '实名认证、权限守卫、审计追踪、内容治理，平台安全运营有保障', color: 'bg-teal-50 text-teal-500' },
]

const roles = [
  { icon: Activity, name: '长者', desc: '便捷录入健康数据、查看社区活动、管理用药、一键求助', gradient: 'from-rose-500 to-orange-400' },
  { icon: HeartPulse, name: '亲属', desc: '远程查看长者健康状态、发送家人留言、代办社区事务', gradient: 'from-sky-500 to-cyan-400' },
  { icon: Bell, name: '社区工作人员', desc: '管理通知活动、派发服务任务、处理投诉、协调资源', gradient: 'from-amber-500 to-yellow-400' },
  { icon: UserCheck, name: '志愿者', desc: '浏览任务大厅、抢单服务、记录工时、积累志愿档案', gradient: 'from-emerald-500 to-green-400' },
  { icon: Shield, name: '管理员', desc: '用户管理、认证审核、论坛治理、审计统计、平台运营', gradient: 'from-gray-600 to-gray-500' },
]

const stats = [
  { value: '5', label: '角色端' },
  { value: '30+', label: '功能模块' },
  { value: '50+', label: 'API接口' },
  { value: '24h', label: '全天候服务' },
]

export default function Landing() {
  const navigate = useNavigate()

  return (
    <div className="min-h-screen bg-white">
      {/* Nav */}
      <nav className="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-gray-100">
        <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center">
              <HeartPulse className="w-4 h-4 text-white" />
            </div>
            <span className="text-base font-bold text-gray-900">养老社区综合服务平台</span>
          </div>
          <div className="flex items-center gap-3">
            <Button variant="ghost" size="sm" onClick={() => navigate('/login')}>
              登录
            </Button>
            <Button size="sm" onClick={() => navigate('/login')} className="rounded-full px-5">
              免费试用
            </Button>
          </div>
        </div>
      </nav>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,_var(--tw-gradient-stops))] from-primary-50 via-white to-white" />
        <div className="absolute top-20 left-1/4 w-72 h-72 bg-primary-200/20 rounded-full blur-3xl" />
        <div className="absolute top-40 right-1/4 w-60 h-60 bg-amber-200/20 rounded-full blur-3xl" />
        <div className="relative max-w-6xl mx-auto px-6 pt-20 pb-28 text-center">
          <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-primary-50 border border-primary-100 text-sm text-primary-700 mb-6">
            <span className="w-1.5 h-1.5 rounded-full bg-primary-500 animate-pulse" />
            面向养老社区的智慧管理平台
          </div>
          <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold text-gray-900 leading-tight tracking-tight">
            让每一位长者
            <br />
            <span className="bg-gradient-to-r from-primary-600 to-emerald-500 bg-clip-text text-transparent">
              安享幸福晚年
            </span>
          </h1>
          <p className="mt-6 text-lg text-gray-500 max-w-2xl mx-auto leading-relaxed">
            覆盖健康监测、社区服务、志愿协同、亲情互动等核心场景，五种角色协同运作，助力构建数字化智慧养老生态
          </p>
          <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
            <Button size="lg" onClick={() => navigate('/login')} className="rounded-full px-8 h-12 text-base gap-2 shadow-lg shadow-primary-200/50">
              立即开始使用 <ArrowRight className="h-4 w-4" />
            </Button>
          </div>

          {/* Stats */}
          <div className="mt-16 grid grid-cols-2 sm:grid-cols-4 gap-6 max-w-2xl mx-auto">
            {stats.map((s) => (
              <div key={s.label} className="text-center">
                <div className="text-3xl font-extrabold text-gray-900">{s.value}</div>
                <div className="mt-1 text-sm text-gray-400">{s.label}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="max-w-6xl mx-auto px-6 py-24">
        <div className="text-center mb-14">
          <h2 className="text-3xl font-bold text-gray-900">核心能力</h2>
          <p className="mt-3 text-gray-500">覆盖养老社区运营管理的各个环节</p>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
          {features.map((f) => (
            <div
              key={f.title}
              className="group p-6 rounded-2xl border border-gray-100 bg-white hover:shadow-xl hover:shadow-gray-100/50 hover:-translate-y-1 transition-all duration-300"
            >
              <div className={`w-12 h-12 rounded-xl ${f.color} flex items-center justify-center`}>
                <f.icon className="h-6 w-6" />
              </div>
              <h3 className="mt-5 text-base font-bold text-gray-900">{f.title}</h3>
              <p className="mt-2 text-sm text-gray-500 leading-relaxed">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Roles */}
      <section className="bg-gray-50 py-24">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center mb-14">
            <h2 className="text-3xl font-bold text-gray-900">多角色使用场景</h2>
            <p className="mt-3 text-gray-500">为每一类用户量身定制工作台体验</p>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            {roles.map((r) => (
              <div key={r.name} className="bg-white rounded-2xl border border-gray-100 p-6 hover:shadow-lg transition-shadow duration-300">
                <div className={`w-10 h-10 rounded-xl bg-gradient-to-br ${r.gradient} flex items-center justify-center`}>
                  <r.icon className="w-5 h-5 text-white" />
                </div>
                <div className="mt-4 text-base font-bold text-gray-900">{r.name}</div>
                <p className="mt-2 text-sm text-gray-500 leading-relaxed">{r.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-24">
        <div className="max-w-4xl mx-auto px-6 text-center">
          <div className="bg-gradient-to-br from-primary-600 to-primary-800 rounded-3xl p-12 sm:p-16 shadow-2xl shadow-primary-900/20">
            <h2 className="text-3xl font-bold text-white">开始构建智慧养老社区</h2>
            <p className="mt-4 text-primary-100 max-w-xl mx-auto">
              立即体验平台全部功能，为您的社区提供数字化管理解决方案
            </p>
            <Button
              size="lg"
              onClick={() => navigate('/login')}
              className="mt-8 rounded-full px-10 h-12 text-base bg-white text-primary-700 hover:bg-primary-50 shadow-lg"
            >
              立即开始
            </Button>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-gray-100 py-10 text-center">
        <div className="flex items-center justify-center gap-2 mb-3">
          <div className="w-6 h-6 rounded-md bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center">
            <HeartPulse className="w-3 h-3 text-white" />
          </div>
          <span className="text-sm font-semibold text-gray-700">养老社区综合服务平台</span>
        </div>
        <p className="text-xs text-gray-400">智慧养老 · 数字社区 · 温暖相伴</p>
      </footer>
    </div>
  )
}
