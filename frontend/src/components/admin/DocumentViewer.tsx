import { useQuery } from "@tanstack/react-query"

import { Download, FileText, OpenNewWindow } from "@/components/icons"
import { Button } from "@/components/ui/button"
import { formatSize } from "@/lib/format"

interface DocumentViewerProps {
  /** Identifies the file in the cache: reading the same one twice costs nothing. */
  id: string
  filename: string
  fileType?: string
  fileSize?: number
  load: () => Promise<Blob>
  onDownload: () => void
}

function kindOf(type: string, filename: string): "pdf" | "image" | "text" | "other" {
  const extension = filename.split(".").pop()?.toLowerCase() ?? ""
  if (type.includes("pdf") || extension === "pdf") return "pdf"
  if (type.startsWith("image/") || ["png", "jpg", "jpeg", "webp", "gif"].includes(extension)) return "image"
  if (type.startsWith("text/") || extension === "txt") return "text"
  return "other"
}

/** Reads a file of a thesis inside the page: the reviewer studies it where the decision is taken. */
export function DocumentViewer({ id, filename, fileType, fileSize, load, onDownload }: DocumentViewerProps) {
  const { data, isLoading, isError } = useQuery({
    queryKey: ["admin/file", id],
    queryFn: async () => {
      const blob = await load()
      // The address stays valid while the page lives: the cache keeps it for the next look.
      return { url: URL.createObjectURL(blob), type: blob.type || fileType || "" }
    },
    staleTime: Infinity,
    gcTime: 10 * 60_000,
  })
  const kind = data ? kindOf(data.type, filename) : "other"

  return (
    <div className="flex h-full min-h-0 flex-col">
      <div className="flex items-center justify-between gap-3 border-b border-border px-4 py-2.5">
        <div className="min-w-0">
          <p className="truncate text-sm font-semibold">{filename}</p>
          {fileSize ? <p className="text-xs text-muted-foreground">{formatSize(fileSize)}</p> : null}
        </div>
        <div className="flex shrink-0 gap-1.5">
          {data && kind !== "other" && (
            <Button asChild variant="ghost" size="sm" className="rounded-full">
              <a href={data.url} target="_blank" rel="noreferrer"><OpenNewWindow /> <span className="hidden sm:inline">Plein écran</span></a>
            </Button>
          )}
          <Button variant="outline" size="sm" className="rounded-full" onClick={onDownload}><Download /> <span className="hidden sm:inline">Télécharger</span></Button>
        </div>
      </div>

      <div className="relative min-h-0 flex-1 bg-secondary">
        {isLoading && <div className="absolute inset-0 grid animate-pulse place-items-center text-sm text-muted-foreground">Ouverture du document…</div>}
        {isError && <div className="absolute inset-0 grid place-items-center px-6 text-center text-sm text-destructive">Ce document n'a pas pu être ouvert. Essayez de le télécharger.</div>}
        {data && (kind === "pdf" || kind === "text") && <iframe src={kind === "pdf" ? `${data.url}#navpanes=0&view=FitH` : data.url} title={filename} className="absolute inset-0 size-full bg-white" />}
        {data && kind === "image" && <img src={data.url} alt={filename} className="absolute inset-0 size-full object-contain p-4" />}
        {data && kind === "other" && (
          <div className="absolute inset-0 grid place-items-center px-6 text-center">
            <div>
              <span className="mx-auto grid size-14 place-items-center rounded-full bg-gold-soft text-accent"><FileText className="size-6" /></span>
              <p className="mt-3 font-medium">Ce type de fichier ne s'affiche pas dans la page.</p>
              <p className="mt-1 text-sm text-muted-foreground">Téléchargez-le pour le lire.</p>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
