import { applyDrafts, type Drafts } from "./content"

/** Messages between the editor of the back office and the site shown in its preview. */
export type SiteMessage =
  | { type: "site:ready" }
  | { type: "site:route"; path: string }
  | { type: "site:select"; key: string | null }
  | { type: "site:focus"; key: string }
  | { type: "site:drafts"; changes: Drafts }

/**
 * Runs inside the preview only: reports the clicks on editable places and shows the drafts the
 * editor sends. Nothing is saved from here.
 */
export function startEditBridge() {
  const origin = window.location.origin
  const post = (message: SiteMessage) => window.parent.postMessage(message, origin)
  document.documentElement.dataset.siteEdit = "true"

  const places = (key: string) => document.querySelectorAll<HTMLElement>(`[data-site-field="${key}"]`)
  const mark = (key: string | null) => {
    document.querySelectorAll("[data-selected]").forEach((element) => element.removeAttribute("data-selected"))
    if (key) places(key).forEach((element) => element.setAttribute("data-selected", "true"))
  }

  // A click on an editable place selects it instead of following the link under it.
  document.addEventListener(
    "click",
    (event) => {
      const key = (event.target as Element | null)?.closest<HTMLElement>("[data-site-field]")?.dataset.siteField
      if (!key) return
      event.preventDefault()
      event.stopPropagation()
      mark(key)
      post({ type: "site:select", key })
    },
    true,
  )

  window.addEventListener("message", (event: MessageEvent<SiteMessage>) => {
    if (event.origin !== origin || event.source !== window.parent) return
    const message = event.data
    if (message.type === "site:drafts") applyDrafts(message.changes)
    if (message.type === "site:select") mark(message.key)
    if (message.type === "site:focus") {
      mark(message.key)
      places(message.key)[0]?.scrollIntoView({ block: "center", behavior: "smooth" })
    }
  })

  let path = ""
  window.setInterval(() => {
    if (window.location.pathname === path) return
    path = window.location.pathname
    post({ type: "site:route", path })
  }, 400)
  post({ type: "site:ready" })
}
