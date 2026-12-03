import { Photo } from "@/components/media/Photo"
import { assetUrl } from "@/lib/assets"
import { editorialPhoto } from "@/lib/photos"

interface CoverProps {
  src?: string | null
  title: string
  className?: string
}

/** The picture of an article or an announcement: its own, or one of the Foundation's photographs. */
export function Cover({ src, title, className }: CoverProps) {
  return <Photo src={assetUrl(src) ?? editorialPhoto(title)} className={className ?? "size-full"} />
}
