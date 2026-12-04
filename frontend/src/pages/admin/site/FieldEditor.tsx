import { ArrowLeft } from "@/components/icons"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import type { SiteField } from "@/lib/site/fields"

import { ImageInput, ImageListInput } from "./ImageInput"
import { problemOf } from "./problemOf"
import type { SiteEditor } from "./useSiteEditor"

interface FieldEditorProps {
  field: SiteField
  editor: SiteEditor
}

const placeholders: Partial<Record<SiteField["kind"], string>> = { link: "https://", email: "nom@domaine.org" }

export function FieldEditor({ field, editor }: FieldEditorProps) {
  const value = editor.valueOf(field.key)
  const problem = problemOf(field, value)
  const change = (next: string) => editor.edit(field.key, next)
  const id = `field-${field.key}`

  return (
    <div className="flex flex-col gap-4">
      <button type="button" onClick={() => editor.select(null)} className="flex items-center gap-1.5 self-start text-sm text-muted-foreground transition-colors hover:text-ink">
        <ArrowLeft className="size-4" /> Tous les champs
      </button>
      <div>
        <p className="text-xs text-muted-foreground">{field.section}</p>
        <label htmlFor={id} className="block text-lg font-semibold">{field.label}</label>
      </div>
      {field.kind === "image" && <ImageInput value={value} onChange={change} optional={field.optional} />}
      {field.kind === "images" && <ImageListInput value={value} onChange={change} />}
      {field.kind === "longtext" && <Textarea id={id} rows={6} value={value} maxLength={field.max} onChange={(event) => change(event.target.value)} />}
      {(field.kind === "text" || field.kind === "link" || field.kind === "email") && (
        <Input id={id} type={field.kind === "email" ? "email" : "text"} value={value} maxLength={field.max} placeholder={placeholders[field.kind]} onChange={(event) => change(event.target.value)} />
      )}
      {(field.kind === "text" || field.kind === "longtext") && field.max && (
        <p className="-mt-2 text-right text-xs text-muted-foreground tabular-nums">{value.length} / {field.max}</p>
      )}
      {problem && <p role="alert" className="text-sm text-destructive">{problem}</p>}
      {field.hint && <p className="text-sm text-muted-foreground">{field.hint}</p>}
      <div className="flex flex-wrap gap-2 border-t border-border pt-4">
        {editor.isDirty(field.key) && (
          <Button type="button" variant="outline" className="rounded-full" onClick={() => editor.discard(field.key)}>Annuler</Button>
        )}
        {editor.isCustom(field.key) && (
          <Button type="button" variant="ghost" className="rounded-full" onClick={() => editor.reset(field.key)}>Rétablir l'original</Button>
        )}
      </div>
    </div>
  )
}
