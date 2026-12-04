import { useEffect, useMemo, useState } from "react"
import { AnimatePresence, motion, useReducedMotion } from "motion/react"

import { photoFor } from "@/lib/photos"

const slots = ["hero", "graduation", "researcher", "lab"]
const INTERVAL = 6500

/** The photographs of the hero, one after the other, each drifting slowly while it is on screen. */
export function HeroBackdrop() {
  const reduce = useReducedMotion()
  const photos = useMemo(() => slots.map((slot) => photoFor(slot)).filter((url): url is string => !!url), [])
  const [index, setIndex] = useState(0)

  useEffect(() => {
    if (photos.length < 2 || reduce) return
    const timer = window.setInterval(() => setIndex((current) => (current + 1) % photos.length), INTERVAL)
    return () => window.clearInterval(timer)
  }, [photos.length, reduce])

  if (photos.length === 0) return <div className="absolute inset-0 bg-gradient-to-br from-ink via-ink to-gold-deep/60" />

  return (
    <div className="absolute inset-0 bg-ink">
      <AnimatePresence initial={false}>
        <motion.img
          key={photos[index]}
          src={photos[index]}
          alt=""
          decoding="async"
          initial={{ opacity: 0, scale: reduce ? 1 : 1.12 }}
          animate={{ opacity: 1, scale: 1 }}
          exit={{ opacity: 0, transition: { duration: 1.4, ease: "easeInOut" } }}
          transition={{ opacity: { duration: 1.4, ease: "easeInOut" }, scale: { duration: INTERVAL / 1000 + 2, ease: "linear" } }}
          className="absolute inset-0 size-full object-cover"
        />
      </AnimatePresence>
    </div>
  )
}
