import { useState, useEffect, useRef } from 'react'
import { messageService } from '@/services/message'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import PageHeader from '@/components/shared/PageHeader'
import EmptyState from '@/components/shared/EmptyState'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Send } from 'lucide-react'

interface Msg {
  id: number; senderId: number; senderName: string; receiverId: number
  content: string; createdAt: string
  [key: string]: unknown
}

export default function FamilyMessages() {
  const { user } = useAuth()
  const [messages, setMessages] = useState<Msg[]>([])
  const [loading, setLoading] = useState(true)
  const [text, setText] = useState('')
  const bottomRef = useRef<HTMLDivElement>(null)

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await messageService.list()
      setMessages(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])
  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }) }, [messages])

  const handleSend = async () => {
    if (!text.trim()) return
    try {
      await messageService.send({ content: text })
      setText('')
      fetch()
    } catch (err: any) {
      toast({ title: '发送失败', description: err.message, variant: 'destructive' })
    }
  }

  return (
    <div className="page-container h-full flex flex-col">
      <PageHeader title="家人留言" description="与绑定长者之间的留言互动" />

      <div className="flex-1 bg-white rounded-xl border border-gray-100 flex flex-col overflow-hidden">
        <div className="flex-1 overflow-y-auto p-4 space-y-3 scrollbar-thin">
          {loading ? (
            <div className="text-center text-sm text-gray-400 py-8">加载中...</div>
          ) : !messages.length ? (
            <EmptyState title="暂无留言" description="发送第一条留言吧" />
          ) : (
            messages.map((msg) => {
              const isMe = msg.senderId === user?.id
              return (
                <div key={msg.id} className={`flex ${isMe ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-[70%] px-4 py-2.5 rounded-2xl text-sm ${isMe ? 'bg-primary-600 text-white rounded-br-md' : 'bg-gray-100 text-gray-800 rounded-bl-md'}`}>
                    {!isMe && <div className="text-xs font-medium mb-1 text-gray-500">{msg.senderName}</div>}
                    <p>{msg.content}</p>
                    <div className={`text-[10px] mt-1 ${isMe ? 'text-primary-200' : 'text-gray-400'}`}>
                      {new Date(msg.createdAt).toLocaleString('zh-CN')}
                    </div>
                  </div>
                </div>
              )
            })
          )}
          <div ref={bottomRef} />
        </div>

        <div className="border-t border-gray-100 p-3 flex gap-2">
          <Input
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="输入留言内容..."
            className="flex-1"
            onKeyDown={(e) => e.key === 'Enter' && handleSend()}
          />
          <Button onClick={handleSend} disabled={!text.trim()} className="shrink-0 gap-1.5">
            <Send className="h-4 w-4" /> 发送
          </Button>
        </div>
      </div>
    </div>
  )
}
