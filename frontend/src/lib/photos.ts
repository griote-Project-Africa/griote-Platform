const files = import.meta.glob<string>("/src/assets/photos/*.{jpg,jpeg,png,webp,avif}", {
  eager: true,
  query: "?url",
  import: "default",
})

/** The photos the Foundation dropped in assets/photos, by file name without extension. */
const library = Object.entries(files).map(([path, url]) => ({
  name: path.split("/").pop()!.replace(/\.[^.]+$/, "").toLowerCase(),
  url,
}))

/** The first photo whose name starts with the slot name: hero.jpg and hero-2.webp both fill "hero". */
export function photoFor(slot: string): string | undefined {
  return library.find((photo) => photo.name === slot || photo.name.startsWith(`${slot}-`) || photo.name.startsWith(`${slot}_`))?.url
}

export const editorialSlots = ["library", "writing", "discussion", "researcher", "campus", "graduation"] as const

/** A stable photo for a piece of content that has no picture of its own. */
export function editorialPhoto(seed: string): string | undefined {
  let hash = 0
  for (let i = 0; i < seed.length; i++) hash = (hash * 31 + seed.charCodeAt(i)) | 0
  const order = editorialSlots.map((slot) => photoFor(slot)).filter((url): url is string => !!url)
  return order.length ? order[Math.abs(hash) % order.length] : undefined
}
