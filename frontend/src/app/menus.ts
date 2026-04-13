import {
  LayoutDashboard, HeartPulse, Pill, Calendar, MessageCircle, Users,
  ClipboardList, Megaphone, Stethoscope, FileText, Shield, UserCheck,
  ListTodo, Clock, Star, AlertTriangle, MapPin, Heart, Settings,
} from 'lucide-react'
import type { MenuItem } from '@/layouts/DashboardLayout'

export const elderMenus: MenuItem[] = [
  { label: '工作台', path: '/elder', icon: LayoutDashboard },
  { label: '健康数据', path: '/elder/health', icon: HeartPulse },
  { label: '用药管理', path: '/elder/medication', icon: Pill },
  { label: '社区活动', path: '/elder/activities', icon: Calendar },
  { label: '社区论坛', path: '/elder/forum', icon: MessageCircle },
  { label: '服务预约', path: '/elder/appointments', icon: Stethoscope },
  { label: '个人中心', path: '/elder/profile', icon: Settings },
]

export const familyMenus: MenuItem[] = [
  { label: '工作台', path: '/family', icon: LayoutDashboard },
  { label: '健康监护', path: '/family/health', icon: Heart },
  { label: '位置追踪', path: '/family/location', icon: MapPin },
  { label: '家人留言', path: '/family/messages', icon: MessageCircle },
  { label: '社区论坛', path: '/family/forum', icon: MessageCircle },
  { label: '个人中心', path: '/family/profile', icon: Settings },
]

export const communityMenus: MenuItem[] = [
  { label: '工作台', path: '/community', icon: LayoutDashboard },
  { label: '通知管理', path: '/community/notices', icon: Megaphone },
  { label: '活动管理', path: '/community/activities', icon: Calendar },
  { label: '长者管理', path: '/community/elders', icon: Users },
  { label: '服务任务', path: '/community/tasks', icon: ClipboardList },
  { label: '预约管理', path: '/community/appointments', icon: Stethoscope },
  { label: '咨询回复', path: '/community/consults', icon: MessageCircle },
  { label: '投诉处理', path: '/community/complaints', icon: AlertTriangle },
  { label: '志愿者管理', path: '/community/volunteers', icon: UserCheck },
]

export const volunteerMenus: MenuItem[] = [
  { label: '工作台', path: '/volunteer', icon: LayoutDashboard },
  { label: '任务大厅', path: '/volunteer/tasks', icon: ListTodo },
  { label: '我的任务', path: '/volunteer/my-tasks', icon: ClipboardList },
  { label: '服务时长', path: '/volunteer/hours', icon: Clock },
  { label: '评价记录', path: '/volunteer/reviews', icon: Star },
  { label: '社区论坛', path: '/volunteer/forum', icon: MessageCircle },
  { label: '个人中心', path: '/volunteer/profile', icon: Settings },
]

export const adminMenus: MenuItem[] = [
  { label: '工作台', path: '/admin', icon: LayoutDashboard },
  { label: '用户管理', path: '/admin/users', icon: Users },
  { label: '认证审核', path: '/admin/verify', icon: Shield },
  { label: '论坛治理', path: '/admin/forum', icon: FileText },
  { label: '举报处理', path: '/admin/reports', icon: AlertTriangle },
  { label: '审计日志', path: '/admin/audit', icon: ClipboardList },
  { label: '系统设置', path: '/admin/settings', icon: Settings },
]
