const files = import.meta.glob<string>("/src/assets/photos/*.{jpg,jpeg,png,webp,avif}", {
  eager: true,
  query: "?url",
  import: "default",
})

const portraits = import.meta.glob<string>("/src/assets/staff/*.{jpg,jpeg,png,webp,avif}", {
  eager: true,
  query: "?url",
  import: "default",
})

const named = (found: Record<string, string>, prefix = "") =>
  Object.entries(found).map(([path, url]) => ({
    name: prefix + path.split("/").pop()!.replace(/\.[^.]+$/, "").toLowerCase(),
    url,
  }))

/** The photos shipped with the site, by file name without extension; portraits start with "staff-". */
const library = [...named(files), ...named(portraits, "staff-")]

export const builtinPhotos: readonly { name: string; url: string }[] = library

/** The first photo whose name starts with the slot name: hero.jpg and hero-2.webp both fill "hero". */
export function photoFor(slot: string): string | undefined {
  return library.find((photo) => photo.name === slot || photo.name.startsWith(`${slot}-`) || photo.name.startsWith(`${slot}_`))?.url
}

/** The same picture every time for the same seed: what stands in for content without one. */
export function pickBySeed<T>(choices: readonly T[], seed: string): T | undefined {
  let hash = 0
  for (let i = 0; i < seed.length; i++) hash = (hash * 31 + seed.charCodeAt(i)) | 0
  return choices.length ? choices[Math.abs(hash) % choices.length] : undefined
}
