import { useState, useEffect } from 'react'
import { forumService } from '@/services/forum'
import { useAuth } from '@/store/auth-context'
import { toast } from '@/hooks/use-toast'
import { formatDate } from '@/lib/utils'
import PageHeader from '@/components/shared/PageHeader'
import EmptyState from '@/components/shared/EmptyState'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Skeleton } from '@/components/ui/skeleton'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from '@/components/ui/dialog'
import { Plus, MessageSquare, ThumbsUp, Eye } from 'lucide-react'

interface Post {
  id: number; title: string; content: string; authorName: string
  views: number; likes: number; comments: number; createdAt: string
  [key: string]: unknown
}

export default function ForumPage() {
  const { user } = useAuth()
  const [posts, setPosts] = useState<Post[]>([])
  const [loading, setLoading] = useState(true)
  const [showCreate, setShowCreate] = useState(false)
  const [form, setForm] = useState({ title: '', content: '' })
  const [submitting, setSubmitting] = useState(false)
  const [detail, setDetail] = useState<Post | null>(null)
  const [comments, setComments] = useState<any[]>([])
  const [commentText, setCommentText] = useState('')

  const fetch = async () => {
    setLoading(true)
    try {
      const res: any = await forumService.listPosts()
      const d = res.data
      setPosts(Array.isArray(d) ? d : d?.records || d?.list || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetch() }, [])

  const handleCreate = async () => {
    if (!form.title.trim() || !form.content.trim()) { toast({ title: '请填写标题和内容', variant: 'destructive' }); return }
    setSubmitting(true)
    try {
      await forumService.createPost(form)
      toast({ title: '发帖成功', variant: 'success' })
      setShowCreate(false)
      setForm({ title: '', content: '' })
      fetch()
    } catch (err: any) {
      toast({ title: '发帖失败', description: err.message, variant: 'destructive' })
    } finally {
      setSubmitting(false)
    }
  }

  const openDetail = async (post: Post) => {
    setDetail(post)
    try {
      const res: any = await forumService.getPost(post.id)
      setComments(res.data?.comments || [])
    } catch { setComments([]) }
  }

  const handleComment = async () => {
    if (!commentText.trim() || !detail) return
    try {
      await forumService.addComment(detail.id, { content: commentText })
      setCommentText('')
      const res: any = await forumService.getPost(detail.id)
      setComments(res.data?.comments || [])
      fetch()
    } catch (err: any) {
      toast({ title: '评论失败', description: err.message, variant: 'destructive' })
    }
  }

  const handleLike = async (id: number) => {
    try {
      await forumService.likePost(id)
      fetch()
    } catch {}
  }

  return (
    <div className="page-container">
      <PageHeader title="社区论坛" description="交流分享，互助互爱" action={<Button onClick={() => setShowCreate(true)} className="gap-1.5"><Plus className="h-4 w-4" /> 发帖</Button>} />

      {loading ? (
        <div className="space-y-4">{Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="h-28 rounded-xl" />)}</div>
      ) : !posts.length ? (
        <EmptyState title="暂无帖子" description="发布第一个帖子吧" />
      ) : (
        <div className="space-y-3">
          {posts.map((p) => (
            <div key={p.id} className="bg-white rounded-xl border border-gray-100 p-5 hover:shadow-md transition-shadow cursor-pointer animate-slide-up" onClick={() => openDetail(p)}>
              <h3 className="font-bold text-gray-900">{p.title}</h3>
              <p className="mt-1.5 text-sm text-gray-500 line-clamp-2">{p.content}</p>
              <div className="mt-3 flex items-center gap-4 text-xs text-gray-400">
                <span>{p.authorName || '匿名'}</span>
                <span>{formatDate(p.createdAt)}</span>
                <span className="flex items-center gap-1"><Eye className="h-3 w-3" />{p.views || 0}</span>
                <span className="flex items-center gap-1"><ThumbsUp className="h-3 w-3" />{p.likes || 0}</span>
                <span className="flex items-center gap-1"><MessageSquare className="h-3 w-3" />{p.comments || 0}</span>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create */}
      <Dialog open={showCreate} onOpenChange={setShowCreate}>
        <DialogContent>
          <DialogHeader><DialogTitle>发布帖子</DialogTitle></DialogHeader>
          <div className="space-y-4 py-2">
            <div><Label>标题</Label><Input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="mt-1.5" /></div>
            <div><Label>内容</Label><Textarea value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} rows={6} className="mt-1.5" /></div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCreate(false)}>取消</Button>
            <Button onClick={handleCreate} disabled={submitting}>{submitting ? '发布中...' : '发布'}</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Detail */}
      <Dialog open={!!detail} onOpenChange={(v) => !v && setDetail(null)}>
        <DialogContent className="sm:max-w-2xl max-h-[80vh] overflow-y-auto">
          <DialogHeader><DialogTitle>{detail?.title}</DialogTitle></DialogHeader>
          <div className="text-xs text-gray-400 flex gap-3 mb-3">
            <span>{detail?.authorName}</span>
            <span>{detail?.createdAt && formatDate(detail.createdAt)}</span>
          </div>
          <p className="text-sm text-gray-700 whitespace-pre-wrap leading-relaxed">{detail?.content}</p>

          <div className="flex gap-2 my-3">
            <Button size="sm" variant="outline" className="gap-1" onClick={() => detail && handleLike(detail.id)}>
              <ThumbsUp className="h-3.5 w-3.5" /> 点赞
            </Button>
          </div>

          <div className="border-t pt-4">
            <h4 className="text-sm font-semibold mb-3">评论 ({comments.length})</h4>
            {comments.length === 0 ? (
              <p className="text-xs text-gray-400">暂无评论</p>
            ) : (
              <div className="space-y-3 mb-4">
                {comments.map((c: any) => (
                  <div key={c.id} className="bg-gray-50 rounded-lg p-3">
                    <div className="flex justify-between text-xs text-gray-400 mb-1">
                      <span className="font-medium text-gray-600">{c.authorName || '匿名'}</span>
                      <span>{formatDate(c.createdAt)}</span>
                    </div>
                    <p className="text-sm text-gray-700">{c.content}</p>
                  </div>
                ))}
              </div>
            )}
            <div className="flex gap-2">
              <Input value={commentText} onChange={(e) => setCommentText(e.target.value)} placeholder="写评论..." className="flex-1" onKeyDown={(e) => e.key === 'Enter' && handleComment()} />
              <Button size="sm" onClick={handleComment} disabled={!commentText.trim()}>评论</Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  )
}
