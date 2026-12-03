import type { ReactNode } from "react"
import { motion } from "motion/react"

import { Photo } from "@/components/media/Photo"
import { EASE, SplitWords } from "@/components/motion/primitives"
import { cn } from "@/lib/utils"

interface PageHeaderProps {
  title: string
  description?: string
  /** A slot of assets/photos for the band behind the title. */
  photo?: string
  /** Controls that sit on the same line as the title: a search field, a set of filters. */
  children?: ReactNode
  className?: string
}

/** A low photographic band that runs under the floating menu: the title and its controls share one line, so the content starts high. */
export function PageHeader({ title, description, photo, children, className }: PageHeaderProps) {
  return (
    <header className="relative isolate overflow-hidden bg-ink text-white">
      <Photo slot={photo} dark className="absolute inset-0 -z-10 opacity-60" />
      <div className="absolute inset-0 -z-10 bg-gradient-to-r from-ink/90 via-ink/65 to-ink/35" />
      <div className="pointer-events-none absolute inset-x-0 top-0 -z-10 h-32 bg-gradient-to-b from-ink/75 to-transparent" />
      <div className={cn("mx-auto flex max-w-7xl flex-col gap-4 px-5 pt-[4.75rem] pb-5 sm:px-8 lg:flex-row lg:items-end lg:justify-between lg:gap-10 lg:pt-[5.75rem] lg:pb-6", className)}>
        <div className="min-w-0">
          <SplitWords text={title} as="h1" className="text-[1.9rem] leading-none text-white sm:text-[2.6rem]" />
          {description && (
            <motion.p className="mt-2 hidden max-w-xl text-white/75 sm:block" initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.7, ease: EASE, delay: 0.25 }}>
              {description}
            </motion.p>
          )}
        </div>
        {children && <div className="w-full lg:w-auto">{children}</div>}
      </div>
    </header>
  )
}
