import api from "@/lib/axios"

/** The address of a file the API serves: it answers with paths such as /api/files/<key>, older data with full URLs. */
export function assetUrl(path?: string | null): string | undefined {
  if (!path) return undefined
  if (/^(https?:|data:|blob:)/.test(path)) return path
  const base = String(api.defaults.baseURL ?? "")
  const origin = /^https?:/.test(base) ? new URL(base).origin : ""
  return `${origin}${path}`
}

export function initials(first?: string, last?: string): string {
  return `${first?.[0] ?? ""}${last?.[0] ?? ""}`.toUpperCase() || "G"
}
