import { useEffect } from "react"

/** Sets the tab title and the description of the page; the tags every page shares live in index.html. */
export function usePageMeta(title: string, description?: string) {
  useEffect(() => {
    document.title = title
    if (!description) return
    const tag = document.querySelector<HTMLMetaElement>('meta[name="description"]')
    if (tag) tag.content = description
  }, [title, description])
}
