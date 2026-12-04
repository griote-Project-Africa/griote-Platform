import { useState } from "react"

import { ArrowDown, ArrowUp, MediaImagePlus, Trash } from "@/components/icons"
import { ImagePicker } from "@/components/site/ImagePicker"
import { Button } from "@/components/ui/button"
import { imageAddress, lines } from "@/lib/site/content"

interface ImageInputProps {
  value: string
  onChange: (value: string) => void
  /** Whether the picture may be removed altogether. */
  optional?: boolean
}

export function ImageInput({ value, onChange, optional }: ImageInputProps) {
  const [picking, setPicking] = useState(false)
  const src = imageAddress(value)
  return (
    <div className="flex flex-col gap-3">
      <div className="aspect-[4/3] overflow-hidden rounded-xl bg-secondary">
        {src ? <img src={src} alt="" className="size-full object-cover" /> : <p className="grid size-full place-items-center text-sm text-muted-foreground">Aucune image</p>}
      </div>
      <div className="flex flex-wrap gap-2">
        <Button type="button" variant="outline" className="rounded-full" onClick={() => setPicking(true)}>
          <MediaImagePlus /> {src ? "Changer l'image" : "Choisir une image"}
        </Button>
        {optional && value && (
          <Button type="button" variant="ghost" className="rounded-full" onClick={() => onChange("")}>
            <Trash /> Retirer
          </Button>
        )}
      </div>
      <ImagePicker open={picking} onOpenChange={setPicking} onPick={onChange} />
    </div>
  )
}

const step = "grid size-9 place-items-center rounded-full text-muted-foreground transition-colors hover:bg-secondary hover:text-ink disabled:opacity-30"

/** A series of pictures that follow one another: add, remove, reorder. */
export function ImageListInput({ value, onChange }: ImageInputProps) {
  const [picking, setPicking] = useState(false)
  const items = lines(value)
  const write = (next: string[]) => onChange(next.join("\n"))
  const move = (from: number, to: number) => {
    const next = [...items]
    next.splice(to, 0, ...next.splice(from, 1))
    write(next)
  }
  return (
    <div className="flex flex-col gap-3">
      <ol className="flex flex-col gap-2">
        {items.map((item, index) => (
          <li key={`${item}-${index}`} className="flex items-center gap-2">
            <span className="aspect-[4/3] w-24 shrink-0 overflow-hidden rounded-lg bg-secondary">
              <img src={imageAddress(item)} alt={`Image ${index + 1}`} className="size-full object-cover" />
            </span>
            <span className="flex-1" />
            <button type="button" className={step} disabled={index === 0} onClick={() => move(index, index - 1)} aria-label={`Monter l'image ${index + 1}`}><ArrowUp className="size-4" /></button>
            <button type="button" className={step} disabled={index === items.length - 1} onClick={() => move(index, index + 1)} aria-label={`Descendre l'image ${index + 1}`}><ArrowDown className="size-4" /></button>
            <button type="button" className={step} disabled={items.length === 1} onClick={() => write(items.filter((_, other) => other !== index))} aria-label={`Retirer l'image ${index + 1}`}><Trash className="size-4" /></button>
          </li>
        ))}
      </ol>
      <Button type="button" variant="outline" className="rounded-full" onClick={() => setPicking(true)}>
        <MediaImagePlus /> Ajouter une image
      </Button>
      <ImagePicker open={picking} onOpenChange={setPicking} onPick={(picked) => write([...items, picked])} />
    </div>
  )
}
