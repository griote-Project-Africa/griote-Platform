import api from "@/lib/axios"
import type { PageResponse } from "@/types/page"

/** The values of the public site changed from the back office, by key. */
export type SiteEntries = Record<string, string>

export interface LibraryImage {
  image_id: number
  url: string
  name: string
  content_type: string
  size_bytes: number
  created_at: string
}

export async function getSiteEntries(): Promise<SiteEntries> {
  const res = await api.get("/site")
  return res.data
}

/** A null value brings the original of the site back. */
export async function saveSiteEntries(entries: Record<string, string | null>): Promise<SiteEntries> {
  const res = await api.patch("/site", { entries })
  return res.data
}

export async function getLibraryImages(page: number, search: string): Promise<PageResponse<LibraryImage>> {
  const res = await api.get("/site/media", { params: { page, limit: 24, search: search || undefined } })
  return res.data
}

export async function uploadLibraryImage(file: File, name?: string): Promise<LibraryImage> {
  const form = new FormData()
  form.append("image", file)
  if (name) form.append("name", name)
  const res = await api.post("/site/media", form, { headers: { "Content-Type": "multipart/form-data" } })
  return res.data
}

export async function renameLibraryImage(imageId: number, name: string): Promise<LibraryImage> {
  const res = await api.patch(`/site/media/${imageId}`, { name })
  return res.data
}

export async function deleteLibraryImage(imageId: number): Promise<void> {
  await api.delete(`/site/media/${imageId}`)
}

/** A picture of the site as a file, so that a form can send it as if it came from the computer. */
export async function fetchImageFile(address: string, name: string): Promise<File> {
  const res = await api.get(new URL(address, window.location.origin).href, { responseType: "blob" })
  const blob = res.data as Blob
  const extension = blob.type.split("/")[1]?.replace("jpeg", "jpg") || "jpg"
  return new File([blob], `${name}.${extension}`, { type: blob.type })
}
