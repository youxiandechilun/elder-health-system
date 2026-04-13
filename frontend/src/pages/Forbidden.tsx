import { useNavigate } from 'react-router-dom'
import { Button } from '@/components/ui/button'

export default function Forbidden() {
  const navigate = useNavigate()
  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-gray-50">
      <h1 className="text-6xl font-bold text-gray-300">403</h1>
      <p className="mt-4 text-lg text-gray-600">没有访问权限</p>
      <Button className="mt-6" onClick={() => navigate(-1 as any)}>返回上一页</Button>
    </div>
  )
}
