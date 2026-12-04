import { useState } from "react"
import { toast } from "sonner"

import { Loader2, MediaImagePlus } from "@/components/icons"
import { ImagePicker } from "@/components/site/ImagePicker"
import { Button } from "@/components/ui/button"
import { imageAddress } from "@/lib/site/content"
import { fetchImageFile } from "@/services/site.service"

interface GalleryButtonProps {
  /** Receives the chosen picture as a file: the form sends it like one from the computer. */
  onFile: (file: File) => void
}

export function GalleryButton({ onFile }: GalleryButtonProps) {
  const [open, setOpen] = useState(false)
  const [loading, setLoading] = useState(false)

  const take = async (value: string, name: string) => {
    setLoading(true)
    try {
      onFile(await fetchImageFile(imageAddress(value)!, name))
    } catch {
      toast.error("Cette image n'a pas pu être reprise.")
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <Button type="button" variant="outline" size="sm" className="rounded-full" disabled={loading} onClick={() => setOpen(true)}>
        {loading ? <Loader2 className="size-4" /> : <MediaImagePlus />} Choisir dans la galerie
      </Button>
      <ImagePicker open={open} onOpenChange={setOpen} onPick={take} />
    </>
  )
}
