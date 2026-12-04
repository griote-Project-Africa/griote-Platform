import { useCallback, useEffect, useRef, useState } from "react"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { toast } from "sonner"

import { apiMessage } from "@/lib/errors"
import { SITE_QUERY, type Drafts } from "@/lib/site/content"
import type { SiteMessage } from "@/lib/site/editBridge"
import { fieldByKey, pageOfPath, SITE_PAGES } from "@/lib/site/fields"
import { getSiteEntries, saveSiteEntries, type SiteEntries } from "@/services/site.service"

/**
 * The state of the "Site" screen: the saved values, the changes not yet saved, the selected field
 * and the dialogue with the site shown in the preview.
 */
export function useSiteEditor() {
  const client = useQueryClient()
  const saved = useQuery({ queryKey: ["site-editor"], queryFn: getSiteEntries, refetchOnWindowFocus: false })
  const [drafts, setDrafts] = useState<Drafts>({})
  const [selected, setSelected] = useState<string | null>(null)
  const [pageId, setPageId] = useState(SITE_PAGES[0].id)
  const [path, setPath] = useState(SITE_PAGES[0].path!)
  const [ready, setReady] = useState(false)
  const frame = useRef<HTMLIFrameElement>(null)

  const original = (key: string) => fieldByKey(key)?.original ?? ""
  const savedValue = (key: string): string | undefined => saved.data?.[key]
  const valueOf = (key: string) => (key in drafts ? drafts[key] ?? original(key) : savedValue(key) ?? original(key))
  const isCustom = (key: string) => (key in drafts ? drafts[key] !== null : savedValue(key) !== undefined)

  const post = useCallback((message: SiteMessage) => frame.current?.contentWindow?.postMessage(message, window.location.origin), [])

  useEffect(() => {
    const listen = (event: MessageEvent<SiteMessage>) => {
      if (event.origin !== window.location.origin || event.source !== frame.current?.contentWindow) return
      const message = event.data
      if (message.type === "site:ready") setReady(true)
      if (message.type === "site:select" && message.key && fieldByKey(message.key)) setSelected(message.key)
      if (message.type === "site:route") {
        const page = pageOfPath(message.path)
        // The home page also shows what is on every page: its tab is left as the admin chose it.
        if (page) setPageId((current) => (current === "general" && page.path === "/" ? current : page.id))
      }
    }
    window.addEventListener("message", listen)
    return () => window.removeEventListener("message", listen)
  }, [])

  // A preview that has just loaded receives every unsaved change.
  const pending = useRef(drafts)
  useEffect(() => {
    pending.current = drafts
  }, [drafts])
  useEffect(() => {
    if (ready) post({ type: "site:drafts", changes: pending.current })
  }, [ready, post])

  const count = Object.keys(drafts).length
  useEffect(() => {
    if (count === 0) return
    const warn = (event: BeforeUnloadEvent) => event.preventDefault()
    window.addEventListener("beforeunload", warn)
    return () => window.removeEventListener("beforeunload", warn)
  }, [count])

  const without = (current: Drafts, key: string) => {
    const next = { ...current }
    delete next[key]
    return next
  }

  /** Changes a field: shown at once in the preview, nothing is saved yet. */
  const edit = (key: string, value: string) => {
    const base = savedValue(key) ?? original(key)
    setDrafts((current) => (value === base ? without(current, key) : { ...current, [key]: value }))
    post({ type: "site:drafts", changes: { [key]: value } })
  }

  /** Prepares the return to the original, effective once saved. */
  const reset = (key: string) => {
    setDrafts((current) => (savedValue(key) === undefined ? without(current, key) : { ...current, [key]: null }))
    post({ type: "site:drafts", changes: { [key]: null } })
  }

  const discard = (key: string) => {
    setDrafts((current) => without(current, key))
    post({ type: "site:drafts", changes: { [key]: savedValue(key) ?? null } })
  }

  const save = useMutation({
    mutationFn: (changes: Drafts) => saveSiteEntries(changes),
    onSuccess: (entries: SiteEntries) => {
      client.setQueryData(["site-editor"], entries)
      client.setQueryData(SITE_QUERY, entries)
      setDrafts({})
      toast.success("Le site est à jour.")
    },
    onError: (error) => toast.error(apiMessage(error, "Les modifications n'ont pas pu être enregistrées.")),
  })

  /** Opens a page of the site in the preview, or only its list of fields when it cannot be shown. */
  const openPage = (id: string) => {
    const page = SITE_PAGES.find((candidate) => candidate.id === id)
    if (!page) return
    setPageId(id)
    setSelected(null)
    if (page.path && page.path !== path) {
      setReady(false)
      setPath(page.path)
    }
  }

  const select = (key: string | null) => {
    setSelected(key)
    post(key ? { type: "site:focus", key } : { type: "site:select", key: null })
  }

  return {
    loading: saved.isLoading,
    failed: saved.isError,
    retry: () => saved.refetch(),
    frame,
    path,
    pageId,
    openPage,
    selected,
    select,
    valueOf,
    isCustom,
    isDirty: (key: string) => key in drafts,
    edit,
    reset,
    discard,
    count,
    discardAll: () => Object.keys(drafts).forEach(discard),
    save: () => save.mutate(drafts),
    saving: save.isPending,
  }
}

export type SiteEditor = ReturnType<typeof useSiteEditor>
