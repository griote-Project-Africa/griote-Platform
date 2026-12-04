import { useState } from "react"

import { AdminPageHeader, AdminTabs, GoldButton, Segmented } from "@/components/admin/AdminComponents"
import { Skeleton } from "@/components/ui/skeleton"
import { usePageMeta } from "@/hooks/usePageMeta"
import { fieldByKey, SITE_FIELDS, SITE_PAGES } from "@/lib/site/fields"

import { FieldEditor } from "./FieldEditor"
import { FieldList } from "./FieldList"
import { PreviewFrame } from "./PreviewFrame"
import { problemOf } from "./problemOf"
import { useSiteEditor } from "./useSiteEditor"

const devices = ["Ordinateur", "Mobile"] as const

/** The texts, links and pictures of the public site, changed on the site itself. */
export default function AdminSite() {
  usePageMeta("Site — Administration Griote Project", "Les contenus du site.")
  const editor = useSiteEditor()
  const [device, setDevice] = useState<(typeof devices)[number]>("Ordinateur")
  const field = editor.selected ? fieldByKey(editor.selected) : undefined
  const invalid = SITE_FIELDS.find((candidate) => editor.isDirty(candidate.key) && problemOf(candidate, editor.valueOf(candidate.key)))
  const hasPreview = !!SITE_PAGES.find((page) => page.id === editor.pageId)?.path

  return (
    <>
      <AdminPageHeader
        title="Site"
        description="Textes, images et liens du site. Cliquez sur un élément entouré dans l'aperçu."
        photo="library"
        action={
          editor.count > 0 && (
            <>
              <button type="button" onClick={editor.discardAll} className="h-10 rounded-full px-4 text-sm font-medium text-white/80 hover:text-white">Tout annuler</button>
              <GoldButton disabled={editor.saving} onClick={() => (invalid ? editor.select(invalid.key) : editor.save())}>
                {editor.saving ? "Enregistrement…" : `Enregistrer (${editor.count})`}
              </GoldButton>
            </>
          )
        }
      />

      {editor.failed && (
        <p role="alert" className="mb-3 rounded-2xl bg-card p-4 text-sm text-destructive">
          Les contenus du site n'ont pas pu être chargés.{" "}
          <button type="button" onClick={editor.retry} className="font-semibold underline">Réessayer</button>
        </p>
      )}

      <div className="mb-3 flex items-center justify-between gap-3">
        <AdminTabs id="site-pages" tabs={SITE_PAGES.map((page) => ({ key: page.id, label: page.label }))} value={editor.pageId} onChange={editor.openPage} className="min-w-0 rounded-2xl bg-card px-2" />
        <div className="hidden shrink-0 rounded-full bg-card xl:block">
          <Segmented id="site-device" options={devices} value={device} onChange={setDevice} />
        </div>
      </div>

      <div className="grid grid-cols-1 items-start gap-4 xl:grid-cols-[minmax(0,1fr)_24rem]">
        <div className="relative hidden xl:block">
          <PreviewFrame frame={editor.frame} path={editor.path} device={device} />
          {!hasPreview && (
            <p className="absolute inset-0 grid place-items-center rounded-2xl bg-card px-8 text-center text-muted-foreground">
              Cette partie du site est réservée aux membres : modifiez-la depuis la liste.
            </p>
          )}
        </div>
        <aside className="rounded-2xl bg-card p-5 xl:max-h-[max(32rem,calc(100svh-15rem))] xl:overflow-y-auto">
          {editor.loading ? (
            <div className="flex flex-col gap-3">
              <Skeleton className="h-6 w-1/2" />
              <Skeleton className="h-16 w-full" />
              <Skeleton className="h-16 w-full" />
            </div>
          ) : field ? (
            <FieldEditor key={field.key} field={field} editor={editor} />
          ) : (
            <FieldList editor={editor} />
          )}
        </aside>
      </div>
    </>
  )
}
