import { Photo } from "@/components/media/Photo"
import { assetUrl } from "@/lib/assets"
import { useFallbackPhoto } from "@/lib/site/content"

interface CoverProps {
  src?: string | null
  title: string
  className?: string
}

/** The picture of an article or an announcement: its own, or one of those chosen for the site. */
export function Cover({ src, title, className }: CoverProps) {
  const fallbackPhoto = useFallbackPhoto()
  return <Photo src={assetUrl(src) ?? fallbackPhoto(title)} className={className ?? "size-full"} />
}
