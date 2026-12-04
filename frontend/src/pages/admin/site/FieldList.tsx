import { NavArrowRight } from "@/components/icons"
import { imageAddress, lines } from "@/lib/site/content"
import { SITE_FIELDS, type SiteField } from "@/lib/site/fields"

import type { SiteEditor } from "./useSiteEditor"

function summary(field: SiteField, value: string) {
  if (field.kind === "images") {
    const count = lines(value).length
    return `${count} image${count > 1 ? "s" : ""}`
  }
  return value.replace(/\*/g, "") || "Vide"
}

/** The fields of the page on screen, section by section. */
export function FieldList({ editor }: { editor: SiteEditor }) {
  const fields = SITE_FIELDS.filter((field) => field.page === editor.pageId)
  const sections = [...new Set(fields.map((field) => field.section))]
  return (
    <div className="flex flex-col gap-5">
      {sections.map((section) => (
        <section key={section}>
          <h2 className="mb-1.5 font-sans text-sm font-semibold tracking-normal">{section}</h2>
          <ul className="flex flex-col">
            {fields.filter((field) => field.section === section).map((field) => {
              const value = editor.valueOf(field.key)
              const picture = field.kind === "image" ? imageAddress(value) : field.kind === "images" ? imageAddress(lines(value)[0] ?? "") : undefined
              return (
                <li key={field.key}>
                  <button type="button" onClick={() => editor.select(field.key)} className="-mx-2 flex w-[calc(100%+1rem)] items-center gap-3 rounded-xl px-2 py-2.5 text-left transition-colors hover:bg-secondary">
                    {picture && <img src={picture} alt="" loading="lazy" className="h-10 w-14 shrink-0 rounded-md object-cover" />}
                    <span className="min-w-0 flex-1">
                      <span className="flex items-center gap-2 text-sm font-medium">
                        {field.label}
                        {editor.isDirty(field.key) && <span className="rounded-full bg-gold-soft px-2 text-xs text-gold-deep">à enregistrer</span>}
                      </span>
                      {field.kind !== "image" && <span className="block truncate text-xs text-muted-foreground">{summary(field, value)}</span>}
                    </span>
                    <NavArrowRight className="size-4 shrink-0 text-muted-foreground" />
                  </button>
                </li>
              )
            })}
          </ul>
        </section>
      ))}
    </div>
  )
}
