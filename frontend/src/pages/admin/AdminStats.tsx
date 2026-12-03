import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { motion } from 'motion/react';
import {
  LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer,
} from 'recharts';
import {
  Activity, Download, Users, AlertTriangle, TrendingUp,
  Globe, Zap, RefreshCw,
} from "@/components/icons";
import { AdminCard, AdminPageHeader, AdminStatsCard, AdminTabs, Segmented } from '@/components/admin';
import { EASE } from '@/components/motion/primitives';
import * as A from '@/services/analytics.service';

// The Foundation's palette only: ink for the main series, terracotta for what needs the eye.
const C = {
  ink: '#111318',
  accent: '#d9552b',
  deep: '#b4411c',
  soft: '#f3c3b1',
  muted: '#9a9ca3',
  grid: '#e9e7e2',
};

const TAB_DAYS: Record<string, number> = { '7j': 7, '30j': 30, '90j': 90 };
const PERIODS = ['7j', '30j', '90j'] as const;
const axisTick = { fontSize: 11, fill: '#62656d' };

function Panel({ title, children, extra, className }: { title: string; children: React.ReactNode; extra?: React.ReactNode; className?: string }) {
  return (
    <AdminCard title={title} action={extra} className={className}>
      {children}
    </AdminCard>
  );
}

function EmptyState({ msg = 'Aucune donnée' }: { msg?: string }) {
  return <p className="py-6 text-center text-sm text-muted-foreground">{msg}</p>;
}

function ChartSkeleton({ h = 220 }: { h?: number }) {
  return <div className="w-full animate-pulse rounded-xl bg-secondary" style={{ height: h }} />;
}

const fmtDay = (d: string) => d?.slice(5); // MM-DD

interface RankedProps {
  rows: { id: string; label: string; hint?: string; value: number }[];
}

/** A ranking as bars: the length says it before the number does. */
function Ranked({ rows }: RankedProps) {
  const max = Math.max(...rows.map(row => row.value), 1);
  return (
    <ol className="space-y-3">
      {rows.map(row => (
        <li key={row.id}>
          <div className="flex items-baseline justify-between gap-3">
            <p className="truncate text-sm font-medium">{row.label}</p>
            <span className="text-sm font-semibold tabular-nums">{row.value}</span>
          </div>
          <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-secondary">
            <motion.div className="h-full origin-left rounded-full bg-accent" initial={{ scaleX: 0 }} animate={{ scaleX: row.value / max }} transition={{ duration: 0.9, ease: EASE }} style={{ width: '100%' }} />
          </div>
          {row.hint && <p className="mt-1 text-xs text-muted-foreground">{row.hint}</p>}
        </li>
      ))}
    </ol>
  );
}

// ── Heatmap ────────────────────────────────────────────────────────────────
function ActivityHeatmap({ data }: { data: A.HeatmapCell[] }) {
  if (!data.length) return <EmptyState />;
  const maxVal = Math.max(...data.map(d => d.event_count), 1);
  const days = ['Dim', 'Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam'];
  const hours = Array.from({ length: 24 }, (_, i) => i);

  const map = new Map<string, number>();
  data.forEach(d => map.set(`${d.day_of_week}-${d.hour_of_day}`, d.event_count));

  return (
    <div className="overflow-x-auto">
      <div className="inline-flex gap-1">
        <div className="flex flex-col gap-[3px] pt-5">
          {days.map(d => (
            <div key={d} className="flex h-4 w-8 items-center text-[10px] text-muted-foreground">{d}</div>
          ))}
        </div>
        <div>
          <div className="mb-1 flex gap-[3px]">
            {hours.map(h => (
              <div key={h} className="w-4 text-center text-[9px] text-muted-foreground">{h % 4 === 0 ? h : ''}</div>
            ))}
          </div>
          {days.map((_, dow) => (
            <div key={dow} className="mb-[3px] flex gap-[3px]">
              {hours.map(hour => {
                const count = map.get(`${dow}-${hour}`) || 0;
                return (
                  <div
                    key={hour}
                    title={`${days[dow]} ${hour}h : ${count} événements`}
                    className={count === 0 ? 'size-4 rounded-[3px] bg-secondary' : 'size-4 rounded-[3px] bg-accent'}
                    // The opacity is computed from the data: Tailwind cannot know it in advance.
                    style={count === 0 ? undefined : { opacity: 0.18 + (count / maxVal) * 0.82 }}
                  />
                );
              })}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function GeoTable({ data }: { data: A.GeoRow[] }) {
  if (!data.length) return <EmptyState />;
  const max = data[0]?.total_events || 1;
  return (
    <div className="max-h-80 space-y-2.5 overflow-y-auto pr-1">
      {data.slice(0, 20).map(row => (
        <div key={row.country_code} className="flex items-center gap-3">
          <span className="w-8 font-mono text-sm text-muted-foreground">{row.country_code}</span>
          <div className="h-2 flex-1 overflow-hidden rounded-full bg-secondary">
            <div className="h-full rounded-full bg-ink" style={{ width: `${(row.total_events / max) * 100}%` }} />
          </div>
          <span className="w-12 text-right text-xs tabular-nums text-muted-foreground">{row.total_events}</span>
          <span className="w-20 text-right text-xs text-muted-foreground">{row.unique_users} membres</span>
        </div>
      ))}
    </div>
  );
}

function ErrorTable({ data }: { data: A.RecentError[] }) {
  if (!data.length) return <EmptyState msg="Aucune erreur récente" />;
  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-border text-xs text-muted-foreground">
            <th className="py-2 pr-3 text-left font-medium">Heure</th>
            <th className="py-2 pr-3 text-left font-medium">Méthode</th>
            <th className="py-2 pr-3 text-left font-medium">Route</th>
            <th className="py-2 pr-3 text-left font-medium">Code</th>
            <th className="py-2 text-right font-medium">ms</th>
          </tr>
        </thead>
        <tbody>
          {data.slice(0, 20).map((e, i) => (
            <tr key={i} className="border-b border-border/60 transition-colors hover:bg-secondary/60">
              <td className="py-2 pr-3 text-muted-foreground">{new Date(e.created_at).toLocaleTimeString('fr-FR')}</td>
              <td className="py-2 pr-3"><span className="rounded-md bg-secondary px-1.5 py-0.5 font-mono text-xs">{e.method}</span></td>
              <td className="max-w-[16rem] truncate py-2 pr-3 font-mono text-xs text-muted-foreground">{e.path}</td>
              <td className="py-2 pr-3"><span className="rounded-md bg-destructive/10 px-1.5 py-0.5 font-mono text-xs text-destructive">{e.status_code}</span></td>
              <td className="py-2 text-right tabular-nums text-muted-foreground">{e.response_ms}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function ChartTooltip() {
  return <Tooltip contentStyle={{ borderRadius: 12, border: 'none', boxShadow: '0 12px 30px -12px rgba(17,19,24,.35)', fontSize: 12 }} cursor={{ stroke: C.grid }} />;
}

// ── Main component ─────────────────────────────────────────────────────────

type TabKey = 'overview' | 'activite' | 'contenu' | 'geo' | 'performance' | 'erreurs';

const TABS: { key: TabKey; label: string; icon: React.ReactNode }[] = [
  { key: 'overview',     label: 'Vue d\'ensemble', icon: <Activity /> },
  { key: 'activite',     label: 'Activité',         icon: <TrendingUp /> },
  { key: 'contenu',      label: 'Contenu',           icon: <Download /> },
  { key: 'geo',          label: 'Géographie',        icon: <Globe /> },
  { key: 'performance',  label: 'Performance',       icon: <Zap /> },
  { key: 'erreurs',      label: 'Erreurs',           icon: <AlertTriangle /> },
];

export default function AdminStats() {
  const qc = useQueryClient();
  const [tab, setTab]     = useState<TabKey>('overview');
  const [period, setPeriod] = useState<(typeof PERIODS)[number]>('30j');
  const days = TAB_DAYS[period];

  // ── Queries ──────────────────────────────────────────────────────────────
  const overview    = useQuery({ queryKey: ['an/overview'],            queryFn: A.getOverview,               staleTime: 30_000 });
  const dlSeries    = useQuery({ queryKey: ['an/dl-series', days],     queryFn: () => A.getDownloadSeries(days), staleTime: 120_000 });
  const actSeries   = useQuery({ queryKey: ['an/act-series', days],    queryFn: () => A.getActivitySeries(days), staleTime: 120_000 });
  const signSeries  = useQuery({ queryKey: ['an/sign-series', days],   queryFn: () => A.getSignupSeries(days),   staleTime: 120_000 });
  const topDepots   = useQuery({ queryKey: ['an/top-depots', days],    queryFn: () => A.getTopDepots(10, days),  staleTime: 120_000 });
  const topArticles = useQuery({ queryKey: ['an/top-articles', days],  queryFn: () => A.getTopArticles(10, days), staleTime: 120_000 });
  const geo         = useQuery({ queryKey: ['an/geo', days],           queryFn: () => A.getGeography(days),      staleTime: 300_000 });
  const heatmap     = useQuery({ queryKey: ['an/heatmap', days],       queryFn: () => A.getActivityHeatmap(days), staleTime: 300_000 });
  const perf        = useQuery({ queryKey: ['an/perf'],                queryFn: () => A.getAPIPerformance(24),   staleTime: 60_000 });
  const errRate     = useQuery({ queryKey: ['an/err-rate'],            queryFn: () => A.getErrorRate(24),        staleTime: 30_000 });
  const errRecent   = useQuery({ queryKey: ['an/err-recent'],          queryFn: () => A.getRecentErrors(50),     staleTime: 30_000 });
  const funnel      = useQuery({ queryKey: ['an/funnel'],              queryFn: A.getUserFunnel,                 staleTime: 300_000 });

  const flushMut = useMutation({
    mutationFn: () => A.flushCache(),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['an/'] }),
  });

  const kpi = overview.data;
  const funnelData = funnel.data ? [
    { name: 'Inscriptions', value: Number(funnel.data.signups)     || 0 },
    { name: 'Connexions',   value: Number(funnel.data.logins)      || 0 },
    { name: 'Dépôts',       value: Number(funnel.data.uploaders)   || 0 },
    { name: 'Téléchargements', value: Number(funnel.data.downloaders) || 0 },
  ] : [];
  const funnelMax = Math.max(...funnelData.map(step => step.value), 1);

  return (
    <div>
      <AdminPageHeader
        title="Tableau de bord"
        description="L'activité de la plateforme, calculée à la demande"
        photo="dakar"
        action={
          <>
            <Segmented id="period" tone="dark" options={PERIODS} value={period} onChange={setPeriod} />
            <button
              onClick={() => flushMut.mutate()}
              disabled={flushMut.isPending}
              aria-label="Actualiser les chiffres"
              className="grid size-10 place-items-center rounded-full bg-white/15 text-white transition-colors hover:bg-white/25 active:scale-95"
            >
              <RefreshCw className={flushMut.isPending ? 'size-4 animate-spin' : 'size-4'} />
            </button>
          </>
        }
      />

      <div className="overflow-hidden rounded-2xl bg-card">
        <AdminTabs id="stats" value={tab} onChange={key => setTab(key as TabKey)} tabs={TABS} className="border-b border-border px-2 sm:px-4" />
      </div>

      <div className="mt-3 space-y-3">
        {tab === 'overview' && (
          <>
            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
              <AdminStatsCard title="Téléchargements 24 h" value={kpi?.downloads24h ?? '—'} icon={<Download />}
                trend={kpi?.downloads24hDelta !== undefined ? { value: kpi.downloads24hDelta, isPositive: kpi.downloads24hDelta >= 0 } : undefined} />
              <AdminStatsCard title="Membres actifs 24 h" value={kpi?.activeUsers24h ?? '—'} icon={<Users />} />
              <AdminStatsCard title="Inscriptions 7 j" value={kpi?.newSignups7d ?? '—'} icon={<TrendingUp />}
                trend={kpi?.newSignups7dDelta !== undefined ? { value: kpi.newSignups7dDelta, isPositive: kpi.newSignups7dDelta >= 0 } : undefined} />
              <AdminStatsCard title="Erreurs 1 h" value={kpi?.errorsCount1h ?? '—'} icon={<AlertTriangle />} />
            </div>

            <div className="grid gap-3 lg:grid-cols-[1.4fr_1fr]">
              <Panel title="Parcours des membres">
                {funnel.isLoading ? <ChartSkeleton h={190} /> : funnelData.length ? (
                  <ol className="space-y-3.5">
                    {funnelData.map((step, i) => (
                      <li key={step.name}>
                        <div className="mb-1.5 flex items-baseline justify-between text-sm">
                          <span className="font-medium">{step.name}</span>
                          <span className="font-semibold tabular-nums">{step.value}</span>
                        </div>
                        <div className="h-3 overflow-hidden rounded-full bg-secondary">
                          <motion.div
                            className={i === 0 ? 'h-full origin-left rounded-full bg-ink' : 'h-full origin-left rounded-full bg-accent'}
                            style={{ width: '100%', opacity: 1 - i * 0.18 }}
                            initial={{ scaleX: 0 }}
                            animate={{ scaleX: step.value / funnelMax }}
                            transition={{ duration: 1, ease: EASE, delay: i * 0.08 }}
                          />
                        </div>
                      </li>
                    ))}
                  </ol>
                ) : <EmptyState />}
              </Panel>

              <Panel title="Taux d'erreur, 24 h">
                {errRate.isLoading ? <ChartSkeleton h={140} /> : errRate.data ? (
                  <div className="space-y-4">
                    <div className="flex items-end justify-between gap-4">
                      <span className={errRate.data.error_rate > 5 ? 'text-5xl font-semibold tracking-tight text-destructive' : 'text-5xl font-semibold tracking-tight text-ink'}>
                        {errRate.data.error_rate}%
                      </span>
                      <div className="text-right text-sm text-muted-foreground">
                        <div>{errRate.data.http_errors} erreurs 4xx</div>
                        <div>{errRate.data.total_requests} requêtes</div>
                        <div>{errRate.data.errors} erreurs serveur</div>
                      </div>
                    </div>
                    <div className="h-2 overflow-hidden rounded-full bg-secondary">
                      <div className={errRate.data.error_rate > 5 ? 'h-full rounded-full bg-destructive' : 'h-full rounded-full bg-ink'} style={{ width: `${Math.min(errRate.data.error_rate, 100)}%` }} />
                    </div>
                    <p className="text-sm text-muted-foreground">
                      {errRate.data.error_rate <= 1 ? 'Tout va bien.' : errRate.data.error_rate <= 5 ? 'Acceptable, à surveiller.' : 'Attention requise.'}
                    </p>
                  </div>
                ) : <EmptyState />}
              </Panel>
            </div>
          </>
        )}

        {tab === 'activite' && (
          <>
            <div className="grid gap-3 lg:grid-cols-2">
              <Panel title={`Téléchargements, ${period}`}>
                {dlSeries.isLoading ? <ChartSkeleton /> : dlSeries.data?.length ? (
                  <ResponsiveContainer width="100%" height={220}>
                    <LineChart data={dlSeries.data}>
                      <CartesianGrid vertical={false} stroke={C.grid} />
                      <XAxis dataKey="day" tickFormatter={fmtDay} tick={axisTick} tickLine={false} axisLine={false} />
                      <YAxis tick={axisTick} tickLine={false} axisLine={false} width={32} />
                      <ChartTooltip />
                      <Line type="monotone" dataKey="count" stroke={C.accent} strokeWidth={2.5} dot={false} name="Téléchargements" />
                    </LineChart>
                  </ResponsiveContainer>
                ) : <EmptyState />}
              </Panel>

              <Panel title={`Inscriptions, ${period}`}>
                {signSeries.isLoading ? <ChartSkeleton /> : signSeries.data?.length ? (
                  <ResponsiveContainer width="100%" height={220}>
                    <LineChart data={signSeries.data}>
                      <CartesianGrid vertical={false} stroke={C.grid} />
                      <XAxis dataKey="day" tickFormatter={fmtDay} tick={axisTick} tickLine={false} axisLine={false} />
                      <YAxis tick={axisTick} tickLine={false} axisLine={false} width={32} />
                      <ChartTooltip />
                      <Line type="monotone" dataKey="count" stroke={C.ink} strokeWidth={2.5} dot={false} name="Inscriptions" />
                    </LineChart>
                  </ResponsiveContainer>
                ) : <EmptyState />}
              </Panel>
            </div>

            <Panel title={`Activité globale, ${period}`}>
              {actSeries.isLoading ? <ChartSkeleton h={180} /> : actSeries.data?.length ? (
                <ResponsiveContainer width="100%" height={200}>
                  <BarChart data={actSeries.data}>
                    <CartesianGrid vertical={false} stroke={C.grid} />
                    <XAxis dataKey="day" tickFormatter={fmtDay} tick={axisTick} tickLine={false} axisLine={false} />
                    <YAxis tick={axisTick} tickLine={false} axisLine={false} width={32} />
                    <ChartTooltip />
                    <Bar dataKey="count" fill={C.ink} radius={[5, 5, 0, 0]} name="Événements" />
                  </BarChart>
                </ResponsiveContainer>
              ) : <EmptyState />}
            </Panel>

            <Panel title="Activité par heure">
              {heatmap.isLoading ? <ChartSkeleton h={130} /> : <ActivityHeatmap data={heatmap.data || []} />}
            </Panel>
          </>
        )}

        {tab === 'contenu' && (
          <div className="grid gap-3 lg:grid-cols-2">
            <Panel title={`Mémoires les plus téléchargés, ${period}`}>
              {topDepots.isLoading ? <ChartSkeleton h={200} /> : topDepots.data?.length ? (
                <Ranked rows={topDepots.data.map(d => ({ id: String(d.depot_id), label: d.title, hint: `${d.unique_downloaders} lecteurs distincts`, value: d.download_count }))} />
              ) : <EmptyState />}
            </Panel>

            <Panel title={`Articles les plus lus, ${period}`}>
              {topArticles.isLoading ? <ChartSkeleton h={200} /> : topArticles.data?.length ? (
                <Ranked rows={topArticles.data.map(a => ({ id: String(a.article_id), label: a.title, value: a.view_count }))} />
              ) : <EmptyState />}
            </Panel>
          </div>
        )}

        {tab === 'geo' && (
          <Panel title={`Répartition géographique, ${period}`}>
            {geo.isLoading ? <ChartSkeleton h={200} /> : <GeoTable data={geo.data || []} />}
          </Panel>
        )}

        {tab === 'performance' && (
          <>
            <Panel title="Temps de réponse de l'API sur 24 h (p50, p95, p99)">
              {perf.isLoading ? <ChartSkeleton h={240} /> : perf.data?.length ? (
                <ResponsiveContainer width="100%" height={260}>
                  <LineChart data={perf.data}>
                    <CartesianGrid vertical={false} stroke={C.grid} />
                    <XAxis dataKey="hour" tickFormatter={v => v?.slice(11, 16)} tick={axisTick} tickLine={false} axisLine={false} />
                    <YAxis tick={axisTick} tickLine={false} axisLine={false} unit="ms" width={48} />
                    <Tooltip contentStyle={{ borderRadius: 12, border: 'none', boxShadow: '0 12px 30px -12px rgba(17,19,24,.35)', fontSize: 12 }} formatter={(v, name) => [`${v}ms`, name]} labelFormatter={v => `Heure : ${String(v).slice(11, 16)}`} />
                    <Line type="monotone" dataKey="p50" stroke={C.muted} strokeWidth={2.5} dot={false} name="p50" />
                    <Line type="monotone" dataKey="p95" stroke={C.ink} strokeWidth={2.5} dot={false} name="p95" />
                    <Line type="monotone" dataKey="p99" stroke={C.accent} strokeWidth={2.5} dot={false} name="p99" />
                  </LineChart>
                </ResponsiveContainer>
              ) : <EmptyState msg="Aucune mesure pour l'instant" />}
            </Panel>

            {perf.data?.length ? (
              <div className="grid grid-cols-3 gap-3">
                {(['p50', 'p95', 'p99'] as const).map(p => {
                  const last = perf.data![perf.data!.length - 1];
                  const val = last?.[p as keyof A.PerfHour] as number;
                  return (
                    <div key={p} className="rounded-2xl bg-card p-4 text-center">
                      <p className="text-sm text-muted-foreground">{p}</p>
                      <p className={p === 'p99' ? 'text-2xl font-semibold text-accent' : 'text-2xl font-semibold'}>{val != null ? `${Math.round(val)} ms` : '—'}</p>
                      <p className="mt-0.5 text-xs text-muted-foreground">dernière heure</p>
                    </div>
                  );
                })}
              </div>
            ) : null}
          </>
        )}

        {tab === 'erreurs' && (
          <>
            {errRate.data && (
              <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
                <AdminStatsCard title="Taux d'erreur" value={`${errRate.data.error_rate}%`} icon={<AlertTriangle />} />
                <AdminStatsCard title="Erreurs 4xx" value={errRate.data.http_errors} icon={<AlertTriangle />} />
                <AdminStatsCard title="Requêtes" value={errRate.data.total_requests} icon={<Activity />} />
                <AdminStatsCard title="Erreurs serveur" value={errRate.data.errors} icon={<AlertTriangle />} />
              </div>
            )}
            <Panel title="Erreurs récentes (code 400 et plus)">
              {errRecent.isLoading ? <ChartSkeleton h={160} /> : <ErrorTable data={errRecent.data || []} />}
            </Panel>
          </>
        )}
      </div>
    </div>
  );
}
