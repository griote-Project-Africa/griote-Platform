import { Link } from "react-router-dom"

import { Clock } from "@/components/icons"
import { formatDate } from "@/lib/format"
import type { Article } from "@/types/article"

import { Cover } from "./Cover"

interface ArticleCardProps {
  article: Article
}

export function ArticleCard({ article }: ArticleCardProps) {
  return (
    <Link to={`/articles/${article.article_id}`} className="group flex flex-col gap-4">
      <div className="aspect-[4/3] overflow-hidden rounded-2xl bg-secondary">
        <div className="size-full transition-transform duration-[900ms] ease-out-expo group-hover:scale-[1.05]">
          <Cover src={article.cover_image_url} title={article.title} />
        </div>
      </div>
      <div className="flex flex-col gap-2">
        <p className="flex items-center gap-2 text-sm text-muted-foreground">
          <span className="rounded-full bg-gold-soft px-2.5 py-0.5 text-xs font-semibold text-gold-deep">{article.category?.name ?? "Blog"}</span>
          {formatDate(article.published_at ?? article.created_at)}
          {article.read_time_minutes ? (
            <span className="flex items-center gap-1">
              <Clock className="size-3.5" />
              {article.read_time_minutes} min
            </span>
          ) : null}
        </p>
        <h3 className="text-[1.45rem] leading-tight transition-colors group-hover:text-accent">{article.title}</h3>
        {article.subtitle && <p className="line-clamp-2 text-muted-foreground">{article.subtitle}</p>}
      </div>
    </Link>
  )
}
