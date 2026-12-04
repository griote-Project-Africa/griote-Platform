import { useSyncExternalStore } from "react"
import { useQuery } from "@tanstack/react-query"

import { assetUrl } from "@/lib/assets"
import { photoFor, pickBySeed } from "@/lib/photos"
import { getSiteEntries, type SiteEntries } from "@/services/site.service"

import { fieldByKey } from "./fields"

/** True inside the preview of the back office: the site opened in a frame with `?edit=1`. */
export const EDIT_MODE: boolean = (() => {
  if (typeof window === "undefined") return false
  return new URLSearchParams(window.location.search).get("edit") === "1" && window.self !== window.top
})()

/** What the editor shows before saving: a value, or null for the original. */
export type Drafts = Record<string, string | null>

let drafts: Drafts = {}
const listeners = new Set<() => void>()
const subscribe = (listener: () => void) => {
  listeners.add(listener)
  return () => listeners.delete(listener)
}
const readDrafts = () => drafts

export function applyDrafts(changes: Drafts) {
  drafts = { ...drafts, ...changes }
  listeners.forEach((listener) => listener())
}

export const SITE_QUERY = ["site"] as const
const CACHE = "griote.site"

function remembered(): SiteEntries | undefined {
  try {
    return JSON.parse(localStorage.getItem(CACHE) ?? "null") ?? undefined
  } catch {
    return undefined
  }
}

/** The changed values of the site. The last ones seen are shown at once, then refreshed. */
function useSiteEntries() {
  return useQuery({
    queryKey: SITE_QUERY,
    queryFn: async () => {
      const entries = await getSiteEntries()
      localStorage.setItem(CACHE, JSON.stringify(entries))
      return entries
    },
    initialData: remembered,
    initialDataUpdatedAt: 0,
    staleTime: 60_000,
    retry: 1,
  }).data
}

/** Reads the values of the site: the draft of the editor, else the saved value, else the original. */
export function useSite(): (key: string) => string {
  const saved = useSiteEntries()
  const pending = useSyncExternalStore(subscribe, readDrafts)
  return (key) => {
    const original = fieldByKey(key)?.original ?? ""
    if (key in pending) return pending[key] ?? original
    return saved?.[key] ?? original
  }
}

/** The address behind a picture value: a photo shipped with the site, or one of the library. */
export function imageAddress(value: string): string | undefined {
  if (!value) return undefined
  return value.startsWith("/") || /^https?:/.test(value) ? assetUrl(value) : photoFor(value)
}

export const lines = (value: string) => value.split("\n").map((line) => line.trim()).filter(Boolean)

export function useSiteImage(key: string): string | undefined {
  return imageAddress(useSite()(key))
}

export function useSiteImages(key: string): string[] {
  return lines(useSite()(key)).map(imageAddress).filter((url): url is string => !!url)
}

/** The picture that stands in for an article or an announcement published without one. */
export function useFallbackPhoto(): (seed: string) => string | undefined {
  const choices = useSiteImages("content.fallback.photos")
  return (seed) => pickBySeed(choices, seed)
}
