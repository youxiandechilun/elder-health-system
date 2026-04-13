import { useEffect, useState } from 'react'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Skeleton } from '@/components/ui/skeleton'
import { healthService } from '@/services/health'
import { toast } from '@/hooks/use-toast'

export default function ElderHealth() {
  const [tab, setTab] = useState('bp')
  const [loading, setLoading] = useState(false)
  const [data, setData] = useState<any[]>([])

  // BP form
  const [systolic, setSystolic] = useState('')
  const [diastolic, setDiastolic] = useState('')
  // Glucose form
  const [glucoseType, setGlucoseType] = useState('fasting')
  const [glucoseValue, setGlucoseValue] = useState('')
  // HR form
  const [hrValue, setHrValue] = useState('')
  // Body form
  const [height, setHeight] = useState('')
  const [weight, setWeight] = useState('')

  const loadData = async (type: string) => {
    setLoading(true)
    try {
      let res: any
      switch (type) {
        case 'bp': res = await healthService.listBp(); break
        case 'glucose': res = await healthService.listGlucose(); break
        case 'hr': res = await healthService.listHr(); break
        case 'body': res = await healthService.listBody(); break
        default: res = { data: [] }
      }
      setData(res.data || [])
    } catch (err: any) {
      toast({ title: '加载失败', description: err.message, variant: 'destructive' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadData(tab) }, [tab])

  const handleSaveBp = async () => {
    if (!systolic || !diastolic) { toast({ title: '请填写完整', variant: 'destructive' }); return }
    try {
      await healthService.saveBp({ systolic: +systolic, diastolic: +diastolic })
      toast({ title: '血压记录成功', variant: 'success' })
      setSystolic(''); setDiastolic('')
      loadData('bp')
    } catch (err: any) { toast({ title: '保存失败', description: err.message, variant: 'destructive' }) }
  }

  const handleSaveGlucose = async () => {
    if (!glucoseValue) { toast({ title: '请填写血糖值', variant: 'destructive' }); return }
    try {
      await healthService.saveGlucose({ type: glucoseType, value: +glucoseValue })
      toast({ title: '血糖记录成功', variant: 'success' })
      setGlucoseValue('')
      loadData('glucose')
    } catch (err: any) { toast({ title: '保存失败', description: err.message, variant: 'destructive' }) }
  }

  const handleSaveHr = async () => {
    if (!hrValue) { toast({ title: '请填写心率值', variant: 'destructive' }); return }
    try {
      await healthService.saveHr({ value: +hrValue })
      toast({ title: '心率记录成功', variant: 'success' })
      setHrValue('')
      loadData('hr')
    } catch (err: any) { toast({ title: '保存失败', description: err.message, variant: 'destructive' }) }
  }

  const handleSaveBody = async () => {
    if (!height || !weight) { toast({ title: '请填写完整', variant: 'destructive' }); return }
    try {
      await healthService.saveBody({ height: +height, weight: +weight })
      toast({ title: '身高体重记录成功', variant: 'success' })
      setHeight(''); setWeight('')
      loadData('body')
    } catch (err: any) { toast({ title: '保存失败', description: err.message, variant: 'destructive' }) }
  }

  return (
    <div className="space-y-6">
      <h1 className="text-xl font-semibold text-gray-900">健康数据</h1>

      <Tabs value={tab} onValueChange={setTab}>
        <TabsList>
          <TabsTrigger value="bp">血压</TabsTrigger>
          <TabsTrigger value="glucose">血糖</TabsTrigger>
          <TabsTrigger value="hr">心率</TabsTrigger>
          <TabsTrigger value="body">身高体重</TabsTrigger>
        </TabsList>

        <TabsContent value="bp">
          <Card>
            <CardHeader><CardTitle className="text-base">录入血压</CardTitle></CardHeader>
            <CardContent>
              <div className="flex gap-3 items-end">
                <div className="flex-1">
                  <Label>收缩压 (mmHg)</Label>
                  <Input className="mt-1" type="number" placeholder="120" value={systolic} onChange={(e) => setSystolic(e.target.value)} />
                </div>
                <div className="flex-1">
                  <Label>舒张压 (mmHg)</Label>
                  <Input className="mt-1" type="number" placeholder="80" value={diastolic} onChange={(e) => setDiastolic(e.target.value)} />
                </div>
                <Button onClick={handleSaveBp}>保存</Button>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="glucose">
          <Card>
            <CardHeader><CardTitle className="text-base">录入血糖</CardTitle></CardHeader>
            <CardContent>
              <div className="flex gap-3 items-end">
                <div className="w-32">
                  <Label>类型</Label>
                  <select className="mt-1 flex h-9 w-full rounded-md border border-gray-300 bg-white px-3 py-1 text-sm" value={glucoseType} onChange={(e) => setGlucoseType(e.target.value)}>
                    <option value="fasting">空腹</option>
                    <option value="postprandial">餐后</option>
                    <option value="random">随机</option>
                  </select>
                </div>
                <div className="flex-1">
                  <Label>血糖值 (mmol/L)</Label>
                  <Input className="mt-1" type="number" step="0.1" placeholder="5.6" value={glucoseValue} onChange={(e) => setGlucoseValue(e.target.value)} />
                </div>
                <Button onClick={handleSaveGlucose}>保存</Button>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="hr">
          <Card>
            <CardHeader><CardTitle className="text-base">录入心率</CardTitle></CardHeader>
            <CardContent>
              <div className="flex gap-3 items-end">
                <div className="flex-1">
                  <Label>心率 (次/分)</Label>
                  <Input className="mt-1" type="number" placeholder="72" value={hrValue} onChange={(e) => setHrValue(e.target.value)} />
                </div>
                <Button onClick={handleSaveHr}>保存</Button>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="body">
          <Card>
            <CardHeader><CardTitle className="text-base">录入身高体重</CardTitle></CardHeader>
            <CardContent>
              <div className="flex gap-3 items-end">
                <div className="flex-1">
                  <Label>身高 (cm)</Label>
                  <Input className="mt-1" type="number" placeholder="170" value={height} onChange={(e) => setHeight(e.target.value)} />
                </div>
                <div className="flex-1">
                  <Label>体重 (kg)</Label>
                  <Input className="mt-1" type="number" step="0.1" placeholder="65" value={weight} onChange={(e) => setWeight(e.target.value)} />
                </div>
                <Button onClick={handleSaveBody}>保存</Button>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      <Card>
        <CardHeader><CardTitle className="text-base">历史记录</CardTitle></CardHeader>
        <CardContent>
          {loading ? (
            <div className="space-y-2">{[1, 2, 3].map(i => <Skeleton key={i} className="h-10" />)}</div>
          ) : data.length === 0 ? (
            <div className="text-center py-8 text-gray-400">暂无记录</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-gray-200">
                    <th className="text-left py-2 px-2 font-medium text-gray-500">时间</th>
                    <th className="text-left py-2 px-2 font-medium text-gray-500">数值</th>
                  </tr>
                </thead>
                <tbody>
                  {data.slice(0, 20).map((item: any, i: number) => (
                    <tr key={i} className="border-b border-gray-100">
                      <td className="py-2 px-2 text-gray-600">{item.recordTime || item.createdAt || '-'}</td>
                      <td className="py-2 px-2 text-gray-900">
                        {tab === 'bp' && `${item.systolic}/${item.diastolic} mmHg`}
                        {tab === 'glucose' && `${item.value} mmol/L (${item.type === 'fasting' ? '空腹' : item.type === 'postprandial' ? '餐后' : '随机'})`}
                        {tab === 'hr' && `${item.value} 次/分`}
                        {tab === 'body' && `${item.height}cm / ${item.weight}kg`}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
