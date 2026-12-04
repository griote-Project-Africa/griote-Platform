import { Fragment } from "react"

import { EditPencil } from "@/components/icons"
import { EDIT_MODE } from "@/lib/site/content"
import { readAccent } from "@/lib/site/accent"
import { fieldByKey } from "@/lib/site/fields"
import { cn } from "@/lib/utils"

/** A button to change a picture that texts and veils cover; seen in the preview only. */
export function EditBadge({ field, className }: { field: string; className?: string }) {
  if (!EDIT_MODE) return null
  return (
    <button
      type="button"
      data-site-field={field}
      className={cn("absolute right-4 bottom-4 z-20 flex h-10 items-center gap-2 rounded-full bg-white px-4 text-sm font-semibold text-ink shadow-lg", className)}
    >
      <EditPencil className="size-4" /> {fieldByKey(field)?.label ?? "Modifier"}
    </button>
  )
}

/** A sentence written with `*accented words*`. */
export function Accented({ value }: { value: string }) {
  const { text, emphasis } = readAccent(value)
  return text.split(" ").map((word, index) => (
    <Fragment key={index}>
      {index > 0 && " "}
      {emphasis.includes(word) ? <span className="accent-word">{word}</span> : word}
    </Fragment>
  ))
}
