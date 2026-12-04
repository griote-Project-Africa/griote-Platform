import { Link } from "react-router-dom"

import { ArrowRight } from "@/components/icons"
import { Reveal } from "@/components/motion/primitives"

interface SectionHeadingProps {
  title: string
  to?: string
  linkLabel?: string
}

export function SectionHeading({ title, to, linkLabel }: SectionHeadingProps) {
  return (
    <Reveal className="mb-8 flex items-end justify-between gap-6 sm:mb-10">
      <h2 className="max-w-2xl text-[2rem] sm:text-[2.6rem]">{title}</h2>
      {to && (
        <Link to={to} className="group flex shrink-0 items-center gap-1.5 text-sm font-semibold">
          {linkLabel}
          <span className="grid size-8 place-items-center rounded-full bg-ink text-white transition-transform duration-300 ease-out-expo group-hover:translate-x-1">
            <ArrowRight className="size-4" />
          </span>
        </Link>
      )}
    </Reveal>
  )
}
