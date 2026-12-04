import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Bar, BarChart, CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

import { AdminPageHeader, AdminStatsCard, Segmented } from '@/components/admin'
import { ChartSkeleton, EmptyState, Panel } from '@/components/admin/charts'
import { C, axisTick, number, tooltipStyle } from '@/components/admin/chartTheme'
import { Activity, AlertTriangle, Clock, RefreshCw, Zap } from '@/components/icons'
import { cn } from '@/lib/utils'
import * as Analytics from '@/services/analytics.service'

const WINDOWS = { '6 h': 6, '24 h': 24, '72 h': 72 } as const
type Range = keyof typeof WINDOWS

type Health = 'ok' | 'watch' | 'down'

const HEALTH: Record<Health, { label: string; text: string; dot: string; tint: string }> = {
  ok: { label: 'Tout fonctionne normalement', text: 'text-success', dot: 'bg-success', tint: 'bg-success/10' },
  watch: { label: 'Fonctionnement dégradé, à surveiller', text: 'text-warning', dot: 'bg-warning', tint: 'bg-warning/10' },
  down: { label: 'Attention requise', text: 'text-destructive', dot: 'bg-destructive', tint: 'bg-destructive/10' },
}

const hourLabel = (value: unknown) => String(value).slice(11, 16)

export default function AdminMonitoring() {
  const queryClient = useQueryClient()
  const [range, setRange] = useState<Range>('24 h')
  const hours = WINDOWS[range]

  const overview = useQuery({ queryKey: ['mon/overview'], queryFn: Analytics.getOverview, staleTime: 30_000, refetchInterval: 60_000 })
  const performance = useQuery({ queryKey: ['mon/perf', hours], queryFn: () => Analytics.getAPIPerformance(hours), staleTime: 60_000, refetchInterval: 60_000 })
  const errorRate = useQuery({ queryKey: ['mon/err-rate', hours], queryFn: () => Analytics.getErrorRate(hours), staleTime: 30_000, refetchInterval: 60_000 })
  const recent = useQuery({ queryKey: ['mon/err-recent'], queryFn: () => Analytics.getRecentErrors(50), staleTime: 30_000, refetchInterval: 60_000 })
  const cache = useQuery({ queryKey: ['mon/cache'], queryFn: Analytics.getCacheStats, staleTime: 30_000 })

  const refresh = useMutation({
    mutationFn: () => Analytics.flushCache(),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['mon'] }),
  })

  const points = performance.data ?? []
  const last = points[points.length - 1]
  const requests = points.reduce((sum, point) => sum + point.request_count, 0)
  const rate = errorRate.data?.error_rate ?? 0
  const serverErrors = overview.data?.errorsCount1h ?? 0
  const p95 = last ? Math.round(last.p95) : 0

  const health: Health = rate > 5 || serverErrors > 5 || p95 > 1500 ? 'down' : rate > 1 || serverErrors > 0 || p95 > 500 ? 'watch' : 'ok'
  const tone = HEALTH[health]
  const hitRate = cache.data && cache.data.hits + cache.data.misses > 0 ? Math.round((cache.data.hits / (cache.data.hits + cache.data.misses)) * 100) : null

  return (
    <div>
      <AdminPageHeader
        title="Monitoring"
        description="La santé technique de la plateforme, mise à jour chaque minute"
        photo="lab"
        action={
          <>
            <Segmented id="monitoring-window" tone="dark" options={Object.keys(WINDOWS) as Range[]} value={range} onChange={setRange} />
            <button
              onClick={() => refresh.mutate()}
              disabled={refresh.isPending}
              aria-label="Actualiser les mesures"
              className="grid size-10 place-items-center rounded-full bg-white/15 text-white transition-colors hover:bg-white/25 active:scale-95"
            >
              <RefreshCw className={cn('size-4', refresh.isPending && 'animate-spin')} />
            </button>
          </>
        }
      />

      <div className={cn('mb-3 flex items-center gap-3 rounded-2xl px-5 py-4', tone.tint)}>
        <span className="relative flex size-3">
          <span className={cn('absolute inline-flex size-full animate-ping rounded-full opacity-60', tone.dot)} />
          <span className={cn('relative inline-flex size-3 rounded-full', tone.dot)} />
        </span>
        <p className={cn('font-semibold', tone.text)}>{tone.label}</p>
        <p className="ml-auto hidden text-sm text-muted-foreground sm:block">{number(requests)} requêtes sur {range}</p>
      </div>

      <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <AdminStatsCard title="Taux d'erreur" value={errorRate.data ? `${rate} %` : '—'} icon={<AlertTriangle />} description={errorRate.data ? `${errorRate.data.http_errors} erreurs 4xx` : undefined} />
        <AdminStatsCard title="Erreurs serveur, 1 h" value={overview.data ? serverErrors : '—'} icon={<Zap />} />
        <AdminStatsCard title="Latence p95" value={last ? `${p95} ms` : '—'} icon={<Clock />} description="95 % des réponses" />
        <AdminStatsCard title="Cache" value={hitRate === null ? '—' : `${hitRate} %`} icon={<Activity />} description={cache.data ? `${number(cache.data.keys)} entrées gardées` : undefined} />
      </div>

      <div className="mt-3 grid gap-3 lg:grid-cols-2">
        <Panel title="Temps de réponse" description="Médiane (p50), p95 et p99, en millisecondes">
          {performance.isLoading ? <ChartSkeleton height={260} /> : points.length ? (
            <>
              <div className="mb-2 flex gap-5 text-sm">
                <span className="flex items-center gap-2"><span className="size-2.5 rounded-full bg-muted-foreground" /> p50</span>
                <span className="flex items-center gap-2"><span className="size-2.5 rounded-full bg-ink" /> p95</span>
                <span className="flex items-center gap-2"><span className="size-2.5 rounded-full bg-accent" /> p99</span>
              </div>
              <ResponsiveContainer width="100%" height={240}>
                <LineChart data={points} margin={{ left: -8, right: 4, top: 8 }}>
                  <CartesianGrid vertical={false} stroke={C.grid} />
                  <XAxis dataKey="hour" tickFormatter={hourLabel} tick={axisTick} tickLine={false} axisLine={false} minTickGap={28} />
                  <YAxis tick={axisTick} tickLine={false} axisLine={false} width={48} />
                  <Tooltip contentStyle={tooltipStyle} formatter={(value, name) => [`${Math.round(Number(value))} ms`, name]} labelFormatter={value => `À ${hourLabel(value)}`} cursor={{ stroke: C.grid }} />
                  <Line type="monotone" dataKey="p50" name="p50" stroke={C.muted} strokeWidth={2.5} dot={false} />
                  <Line type="monotone" dataKey="p95" name="p95" stroke={C.ink} strokeWidth={2.5} dot={false} />
                  <Line type="monotone" dataKey="p99" name="p99" stroke={C.accent} strokeWidth={2.5} dot={false} />
                </LineChart>
              </ResponsiveContainer>
            </>
          ) : <EmptyState message="Aucune mesure pour l'instant" />}
        </Panel>

        <Panel title="Trafic de l'API" description="Requêtes reçues par heure">
          {performance.isLoading ? <ChartSkeleton height={260} /> : points.length ? (
            <ResponsiveContainer width="100%" height={262}>
              <BarChart data={points} margin={{ left: -8, right: 4, top: 8 }}>
                <CartesianGrid vertical={false} stroke={C.grid} />
                <XAxis dataKey="hour" tickFormatter={hourLabel} tick={axisTick} tickLine={false} axisLine={false} minTickGap={28} />
                <YAxis tick={axisTick} tickLine={false} axisLine={false} width={48} />
                <Tooltip contentStyle={tooltipStyle} labelFormatter={value => `À ${hourLabel(value)}`} cursor={{ fill: C.grid, opacity: 0.5 }} />
                <Bar dataKey="request_count" name="Requêtes" fill={C.ink} radius={[5, 5, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : <EmptyState message="Aucune mesure pour l'instant" />}
        </Panel>
      </div>

      <Panel title="Erreurs récentes" description="Les réponses en code 400 et plus" className="mt-3">
        {recent.isLoading ? <ChartSkeleton height={160} /> : recent.data?.length ? (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border text-xs text-muted-foreground">
                  <th className="py-2 pr-3 text-left font-medium">Heure</th>
                  <th className="py-2 pr-3 text-left font-medium">Méthode</th>
                  <th className="py-2 pr-3 text-left font-medium">Route</th>
                  <th className="py-2 pr-3 text-left font-medium">Code</th>
                  <th className="py-2 text-right font-medium">Durée</th>
                </tr>
              </thead>
              <tbody>
                {recent.data.slice(0, 20).map((error, index) => (
                  <tr key={index} className="border-b border-border/60 transition-colors hover:bg-secondary/60">
                    <td className="py-2 pr-3 whitespace-nowrap text-muted-foreground">{new Date(error.created_at).toLocaleString('fr-FR', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })}</td>
                    <td className="py-2 pr-3"><span className="rounded-md bg-secondary px-1.5 py-0.5 font-mono text-xs">{error.method}</span></td>
                    <td className="max-w-[20rem] truncate py-2 pr-3 font-mono text-xs text-muted-foreground">{error.path}</td>
                    <td className="py-2 pr-3"><span className="rounded-md bg-destructive/10 px-1.5 py-0.5 font-mono text-xs text-destructive">{error.status_code}</span></td>
                    <td className="py-2 text-right tabular-nums text-muted-foreground">{error.response_ms} ms</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : <EmptyState message="Aucune erreur récente" />}
      </Panel>
    </div>
  )
}
