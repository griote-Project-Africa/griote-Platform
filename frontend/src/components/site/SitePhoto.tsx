import { Photo } from "@/components/media/Photo"
import { useSiteImage } from "@/lib/site/content"

interface SitePhotoProps {
  /** The key of a picture of the site. */
  field: string
  className?: string
  imgClassName?: string
  dark?: boolean
}

/** A picture the team can change from the back office. */
export function SitePhoto({ field, ...props }: SitePhotoProps) {
  return <Photo src={useSiteImage(field)} {...props} />
}
