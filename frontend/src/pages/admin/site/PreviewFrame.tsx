import { useEffect, useRef, useState, type RefObject } from "react"

import { cn } from "@/lib/utils"

interface PreviewFrameProps {
  frame: RefObject<HTMLIFrameElement>
  path: string
  device: "Ordinateur" | "Mobile"
}

const sizes = { Ordinateur: 1280, Mobile: 390 }

/** The real site, drawn at the width of the chosen device and scaled to the room there is. */
export function PreviewFrame({ frame, path, device }: PreviewFrameProps) {
  const box = useRef<HTMLDivElement>(null)
  const [room, setRoom] = useState({ width: 0, height: 0 })

  useEffect(() => {
    if (!box.current) return
    const observer = new ResizeObserver(([entry]) => setRoom({ width: entry.contentRect.width, height: entry.contentRect.height }))
    observer.observe(box.current)
    return () => observer.disconnect()
  }, [])

  const width = sizes[device]
  const scale = room.width ? Math.min(1, room.width / width) : 1

  return (
    <div ref={box} className="h-[calc(100svh-15rem)] min-h-[32rem] overflow-hidden rounded-2xl bg-card">
      <iframe
        key={path}
        ref={frame}
        title="Aperçu du site"
        src={`${path}?edit=1`}
        style={{ width, height: room.height / scale, transform: `scale(${scale})`, marginLeft: Math.max(0, (room.width - width * scale) / 2) }}
        className={cn("origin-top-left border-0 bg-white", device === "Mobile" && "border-x border-border")}
      />
    </div>
  )
}
