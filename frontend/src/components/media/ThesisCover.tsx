import { cn } from "@/lib/utils"

const tones = [
  "bg-ink text-white",
  "bg-accent text-white",
  "bg-[#14463a] text-white",
  "bg-[#e9dfcf] text-ink",
  "bg-[#2c3350] text-white",
]

function tone(seed: string): string {
  let hash = 0
  for (let i = 0; i < seed.length; i++) hash = (hash * 31 + seed.charCodeAt(i)) | 0
  return tones[Math.abs(hash) % tones.length]
}

interface ThesisCoverProps {
  title: string
  year?: number | null
  level?: string
  institution?: string | null
  seed?: string
  className?: string
}

/** The cover of a thesis, typeset like a book jacket. Its type scales with its width, so it is as legible small as large. */
export function ThesisCover({ title, year, level, institution, seed, className }: ThesisCoverProps) {
  return (
    <div
      className={cn(
        "@container relative aspect-[3/4] overflow-hidden rounded-[0.35rem_0.9rem_0.9rem_0.35rem] shadow-[0_18px_40px_-22px_rgba(17,19,24,0.55)]",
        tone(seed ?? title),
        className,
      )}
    >
      <span aria-hidden className="absolute inset-y-0 left-0 w-[4cqw] bg-black/20" />
      <span aria-hidden className="absolute inset-y-0 left-[4cqw] w-px bg-white/25" />
      <div className="absolute inset-0 flex flex-col justify-between py-[9cqw] pr-[8cqw] pl-[12cqw]">
        <p className="text-[5cqw] font-semibold tracking-[0.14em] uppercase opacity-80">{[level, year].filter(Boolean).join(" · ")}</p>
        <p className="line-clamp-6 text-[10cqw] leading-[1.1] font-semibold tracking-[-0.02em] text-balance">{title}</p>
        <p className="line-clamp-2 text-[5.4cqw] opacity-75">{institution}</p>
      </div>
    </div>
  )
}
