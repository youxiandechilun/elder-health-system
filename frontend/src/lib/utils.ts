import { type ClassValue, clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

export function formatDate(date: string | Date | undefined | null): string {
  if (!date) return '-'
  const d = new Date(date)
  const pad = (n: number) => n.toString().padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

export function formatShortDate(date: string | Date | undefined | null): string {
  if (!date) return '-'
  const d = new Date(date)
  const pad = (n: number) => n.toString().padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

export const ROLE_MAP: Record<string, string> = {
  elder: '长者',
  family: '亲属',
  community: '社区工作人员',
  volunteer: '志愿者',
  admin: '管理员',
}

export const ROLE_ROUTE_MAP: Record<string, string> = {
  elder: '/elder',
  family: '/family',
  community: '/community',
  volunteer: '/volunteer',
  admin: '/admin',
}
