import type { ReactNode } from 'react'
import { cn } from '@/lib/utils'
import EmptyState from './EmptyState'
import { Skeleton } from '@/components/ui/skeleton'

export interface Column<T> {
  key: string
  title: string
  width?: string
  render?: (row: T, index: number) => ReactNode
}

interface DataTableProps<T> {
  columns: Column<T>[]
  data: T[]
  loading?: boolean
  emptyText?: string
  rowKey?: (row: T, index: number) => string | number
}

export default function DataTable<T extends Record<string, unknown>>({
  columns, data, loading, emptyText, rowKey,
}: DataTableProps<T>) {
  if (loading) {
    return (
      <div className="table-container">
        <div className="p-4 space-y-3">
          {Array.from({ length: 5 }).map((_, i) => (
            <Skeleton key={i} className="h-10 w-full rounded-lg" />
          ))}
        </div>
      </div>
    )
  }

  if (!data.length) {
    return (
      <div className="table-container">
        <EmptyState title={emptyText} />
      </div>
    )
  }

  return (
    <div className="table-container overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-gray-100 bg-gray-50/60">
            {columns.map((col) => (
              <th
                key={col.key}
                className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider"
                style={col.width ? { width: col.width } : undefined}
              >
                {col.title}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-50">
          {data.map((row, idx) => (
            <tr
              key={rowKey ? rowKey(row, idx) : idx}
              className="hover:bg-gray-50/50 transition-colors"
            >
              {columns.map((col) => (
                <td key={col.key} className="px-4 py-3 text-gray-700">
                  {col.render ? col.render(row, idx) : (row[col.key] as ReactNode) ?? '-'}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
