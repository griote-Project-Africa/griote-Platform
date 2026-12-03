import type { ReactNode } from "react"

import { StatusBadge } from "@/components/brand/StatusBadge"
import { Search, TrendingDown, TrendingUp } from "@/components/icons"
import { initials } from "@/lib/assets"
import { cn } from "@/lib/utils"

export { StatusBadge }

interface AdminPageHeaderProps {
  title: string
  description?: string
  action?: ReactNode
  className?: string
}

export function AdminPageHeader({ title, description, action, className }: AdminPageHeaderProps) {
  return (
    <div className={cn("mb-6 flex flex-col gap-4 sm:mb-8 sm:flex-row sm:items-end sm:justify-between", className)}>
      <div>
        <h1 className="text-[1.75rem] sm:text-3xl">{title}</h1>
        {description && <p className="mt-1.5 text-muted-foreground">{description}</p>}
      </div>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  )
}

interface AdminStatsCardProps {
  title: string
  value: string | number
  description?: string
  icon: ReactNode
  iconColor?: string
  accentColor?: string
  trend?: { value: number; isPositive: boolean }
  onClick?: () => void
  active?: boolean
}

/** A figure of the dashboard. The colour props of the previous design are accepted and ignored: the palette is the Foundation's. */
export function AdminStatsCard({ title, value, description, icon, trend, onClick, active }: AdminStatsCardProps) {
  const Tag = onClick ? "button" : "div"
  return (
    <Tag
      onClick={onClick}
      className={cn(
        "relative w-full overflow-hidden rounded-2xl border bg-card p-5 text-left transition-[transform,border-color,box-shadow] duration-300 ease-out-expo",
        active ? "border-primary" : "border-border",
        onClick && "cursor-pointer hover:-translate-y-0.5 hover:border-primary/40 hover:shadow-[0_14px_30px_-20px_rgba(12,16,51,0.4)] active:scale-[0.99]",
      )}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <p className="mb-2 text-xs font-semibold tracking-[0.14em] text-muted-foreground uppercase">{title}</p>
          <p className="text-display truncate text-3xl text-ink tabular-nums">{value}</p>
          {(description || trend) && (
            <p className="mt-2 flex items-center gap-1.5 text-sm text-muted-foreground">
              {trend && (
                <span className={cn("inline-flex items-center gap-0.5 font-semibold", trend.isPositive ? "text-success" : "text-destructive")}>
                  {trend.isPositive ? <TrendingUp className="size-4" /> : <TrendingDown className="size-4" />}
                  {Math.abs(trend.value)}%
                </span>
              )}
              {description}
            </p>
          )}
        </div>
        <span className="grid size-11 shrink-0 place-items-center rounded-xl bg-blue-soft text-primary [&_svg]:size-5">{icon}</span>
      </div>
    </Tag>
  )
}

interface AdminCardProps {
  title?: string
  description?: string
  children: ReactNode
  className?: string
  icon?: ReactNode
  action?: ReactNode
  noPadding?: boolean
}

export function AdminCard({ title, description, children, className, icon, action, noPadding }: AdminCardProps) {
  return (
    <section className={cn("overflow-hidden rounded-2xl border border-border bg-card", className)}>
      {(title || action) && (
        <div className="flex items-center justify-between gap-3 border-b border-border px-5 py-4 sm:px-6">
          <div className="flex items-center gap-3">
            {icon && <span className="grid size-9 place-items-center rounded-lg bg-blue-soft text-primary [&_svg]:size-[1.1rem]">{icon}</span>}
            <div>
              {title && <h2 className="font-sans text-base font-semibold tracking-normal">{title}</h2>}
              {description && <p className="text-sm text-muted-foreground">{description}</p>}
            </div>
          </div>
          {action && <div>{action}</div>}
        </div>
      )}
      <div className={noPadding ? "" : "p-5 sm:p-6"}>{children}</div>
    </section>
  )
}

interface AdminEmptyStateProps {
  title: string
  description?: string
  icon?: ReactNode
  action?: ReactNode
}

export function AdminEmptyState({ title, description, icon, action }: AdminEmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-16 text-center">
      {icon && <span className="grid size-14 place-items-center rounded-full bg-secondary text-muted-foreground [&_svg]:size-6">{icon}</span>}
      <h3 className="text-display text-xl">{title}</h3>
      {description && <p className="max-w-sm text-sm text-muted-foreground">{description}</p>}
      {action}
    </div>
  )
}

interface TableProps {
  children: ReactNode
  className?: string
}

export function AdminTable({ children, className }: TableProps) {
  return (
    <div className={cn("overflow-hidden rounded-2xl border border-border bg-card", className)}>
      <div className="overflow-x-auto">
        <table className="w-full">{children}</table>
      </div>
    </div>
  )
}

export function AdminTableHeader({ children }: { children: ReactNode }) {
  return <thead className="border-b border-border bg-secondary/60">{children}</thead>
}

export function AdminTableBody({ children }: { children: ReactNode }) {
  return <tbody className="divide-y divide-border">{children}</tbody>
}

export function AdminTableRow({ children, className }: TableProps) {
  return <tr className={cn("transition-colors hover:bg-secondary/40", className)}>{children}</tr>
}

export function AdminTableHead({ children, className }: TableProps) {
  return <th className={cn("px-4 py-3 text-left text-xs font-semibold tracking-[0.12em] whitespace-nowrap text-muted-foreground uppercase", className)}>{children}</th>
}

export function AdminTableCell({ children, className }: TableProps) {
  return <td className={cn("px-4 py-3.5 text-sm", className)}>{children}</td>
}

interface ActionButtonProps {
  icon: ReactNode
  title: string
  onClick: () => void
  variant?: "default" | "danger" | "success" | "warning" | "info"
  disabled?: boolean
}

const actionStyles = {
  default: "text-muted-foreground hover:bg-secondary hover:text-foreground",
  danger: "text-destructive hover:bg-destructive/10",
  success: "text-success hover:bg-success/10",
  warning: "text-warning hover:bg-warning/10",
  info: "text-primary hover:bg-blue-soft",
} as const

export function ActionButton({ icon, title, onClick, variant = "default", disabled }: ActionButtonProps) {
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      title={title}
      aria-label={title}
      className={cn("grid size-9 place-items-center rounded-lg transition-[background-color,color,transform] duration-150 active:scale-90 disabled:cursor-not-allowed disabled:opacity-40 [&_svg]:size-[1.1rem]", actionStyles[variant])}
    >
      {icon}
    </button>
  )
}

interface GoldButtonProps {
  children: ReactNode
  onClick?: () => void
  disabled?: boolean
  type?: "button" | "submit"
  size?: "sm" | "md"
  className?: string
  icon?: ReactNode
}

/** The main action of a screen: gold on ink, the colours of the logo. */
export function GoldButton({ children, onClick, disabled, type = "button", size = "md", className, icon }: GoldButtonProps) {
  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={cn(
        "inline-flex items-center justify-center gap-2 rounded-lg bg-accent font-semibold text-accent-foreground transition-[transform,background-color] duration-200 hover:bg-accent/85 active:scale-[0.97] disabled:pointer-events-none disabled:opacity-50 [&_svg]:size-[1.05rem]",
        size === "md" ? "h-10 px-4 text-[0.92rem]" : "h-8 px-3 text-[0.84rem]",
        className,
      )}
    >
      {icon}
      {children}
    </button>
  )
}

interface SearchInputProps {
  value: string
  onChange: (value: string) => void
  placeholder?: string
  className?: string
}

export function SearchInput({ value, onChange, placeholder = "Rechercher…", className }: SearchInputProps) {
  return (
    <label className={cn("relative block", className)}>
      <Search className="pointer-events-none absolute top-1/2 left-3.5 size-[1.1rem] -translate-y-1/2 text-muted-foreground" />
      <input
        type="search"
        value={value}
        onChange={(event) => onChange(event.target.value)}
        placeholder={placeholder}
        aria-label={placeholder}
        className="h-11 w-full rounded-lg border border-input bg-card pr-4 pl-10 text-base outline-none transition-[border-color,box-shadow] placeholder:text-muted-foreground/80 focus-visible:border-primary focus-visible:ring-[3px] focus-visible:ring-ring/20 md:text-[0.95rem]"
      />
    </label>
  )
}

const avatarColors = ["bg-primary", "bg-ink", "bg-gold-deep", "bg-success", "bg-destructive"]

export function UserAvatar({ firstName, lastName, size = 8 }: { firstName: string; lastName: string; size?: number }) {
  const color = avatarColors[((firstName.charCodeAt(0) || 0) + (lastName.charCodeAt(0) || 0)) % avatarColors.length]
  return (
    <span
      className={cn("grid shrink-0 place-items-center rounded-full text-xs font-semibold text-white", color)}
      // The size is a number chosen by the caller: Tailwind cannot generate a class for a value it only learns at runtime.
      style={{ width: `${size * 0.25}rem`, height: `${size * 0.25}rem` }}
    >
      {initials(firstName, lastName)}
    </span>
  )
}
