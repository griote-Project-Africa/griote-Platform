import { Link } from "react-router-dom"

import { cn } from "@/lib/utils"

import { GrioteMark } from "./GrioteMark"

interface LogoProps {
  className?: string
  /** Light variant for dark backgrounds. */
  inverse?: boolean
  compact?: boolean
}

export function Logo({ className, inverse = false, compact = false }: LogoProps) {
  return (
    <Link to="/" className={cn("group inline-flex items-center gap-1", className)} aria-label="Griote Foundation, accueil">
      <GrioteMark className="size-11 transition-transform duration-500 ease-out-expo group-hover:scale-105" />
      {!compact && (
        <span className="leading-none">
          <span className={cn("block text-[1.2rem] font-bold tracking-[0.06em] uppercase transition-colors", inverse ? "text-white" : "text-ink")}>Griote</span>
          <span className={cn("mt-1 block text-[0.6rem] font-semibold tracking-[0.34em] uppercase transition-colors", inverse ? "text-white/75" : "text-muted-foreground")}>Foundation</span>
        </span>
      )}
    </Link>
  )
}
