import { Link } from "react-router-dom"

import { Pin } from "@/components/icons"
import { excerpt, formatDate } from "@/lib/format"
import type { Announcement } from "@/types/announcement"

import { Cover } from "./Cover"

interface AnnouncementCardProps {
  announcement: Announcement
}

export function AnnouncementCard({ announcement }: AnnouncementCardProps) {
  return (
    <Link
      to={`/annonces/${announcement.announcement_id}`}
      className="group flex gap-5 rounded-2xl border border-border p-3 transition-[border-color,box-shadow,transform] duration-300 ease-out-expo hover:-translate-y-0.5 hover:border-ink/30 hover:shadow-[0_18px_36px_-24px_rgba(17,19,24,0.4)]"
    >
      <div className="size-28 shrink-0 overflow-hidden rounded-xl sm:size-32">
        <div className="size-full transition-transform duration-700 ease-out-expo group-hover:scale-[1.07]">
          <Cover src={announcement.cover_image_url} title={announcement.title} />
        </div>
      </div>
      <div className="flex min-w-0 flex-col justify-center gap-1.5 pr-2">
        <p className="flex items-center gap-1.5 text-sm text-muted-foreground">
          {announcement.is_featured && <Pin className="size-3.5 text-accent" />}
          {formatDate(announcement.published_at ?? announcement.created_at)}
        </p>
        <h3 className="line-clamp-2 text-xl leading-tight transition-colors group-hover:text-accent">{announcement.title}</h3>
        <p className="line-clamp-2 text-sm text-muted-foreground">{excerpt(announcement.content, 110)}</p>
      </div>
    </Link>
  )
}
