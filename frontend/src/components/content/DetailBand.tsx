import type { ReactNode } from "react"
import { Link } from "react-router-dom"

import { ArrowLeft } from "@/components/icons"
import { Photo } from "@/components/media/Photo"
import { EditBadge } from "@/components/site/editable"
import { useSiteImage } from "@/lib/site/content"
import { cn } from "@/lib/utils"

interface DetailBandProps {
  back: { to: string; label: string }
  /** The picture of the content itself. */
  src?: string
  /** The site picture shown when the content has none. */
  field: string
  children: ReactNode
  className?: string
}

/** The head of a detail page: the title is laid over the picture of the content, so the text below starts high. */
export function DetailBand({ back, src, field, children, className }: DetailBandProps) {
  const fallback = useSiteImage(field)
  return (
    <header className="relative isolate overflow-hidden bg-ink text-white">
      <Photo src={src ?? fallback} dark className="absolute inset-0 -z-10 opacity-60" />
      <div className="absolute inset-0 -z-10 bg-gradient-to-t from-ink/95 via-ink/60 to-ink/50" />
      <div className="pointer-events-none absolute inset-x-0 top-0 -z-10 h-32 bg-gradient-to-b from-ink/75 to-transparent" />
      {!src && <EditBadge field={field} className="top-[4.25rem] bottom-auto sm:top-24" />}
      <div className={cn("mx-auto max-w-5xl px-5 pt-[4.75rem] pb-8 sm:px-8 lg:pt-[5.75rem] lg:pb-10", className)}>
        <Link to={back.to} className="mb-6 inline-flex items-center gap-1.5 text-sm text-white/70 transition-colors hover:text-white">
          <ArrowLeft className="size-4" /> {back.label}
        </Link>
        {children}
      </div>
    </header>
  )
}
