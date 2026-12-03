import { Link } from "react-router-dom"

import { Logo } from "@/components/brand/Logo"
import { Facebook, Linkedin, Mail, Youtube } from "@/components/icons"

const columns = [
  {
    title: "Explorer",
    links: [
      { to: "/depots", label: "Mémoires" },
      { to: "/articles", label: "Blog" },
      { to: "/annonces", label: "Annonces" },
    ],
  },
  {
    title: "La Fondation",
    links: [
      { to: "/a-propos", label: "À propos" },
      { to: "/a-propos/bureau-executif", label: "Bureau exécutif" },
      
    ],
  },
  {
    title: "Participer",
    links: [
      { to: "/inscription", label: "Créer un compte" },
      { to: "/mon-compte/depot-creation", label: "Déposer un mémoire" },
      { to: "/connexion", label: "Se connecter" },
    ],
  },
]

export function SiteFooter() {
  return (
    <footer className="mt-0 bg-ink text-white/80">
      <div className="mx-auto max-w-7xl px-4 pb-32 pt-14 sm:px-6 lg:px-10 lg:pb-12">
        <div className="grid gap-12 lg:grid-cols-[1.4fr_2fr]">
          <div className="space-y-5">
            <Logo inverse />
            <p className="max-w-sm text-[0.95rem] leading-relaxed text-white/65">
              Encourager et valoriser les travaux de recherche africains.
            </p>
            <div className="flex items-center gap-2">
              {[
                { icon: Linkedin, label: "LinkedIn", href: "https://www.linkedin.com" },
                { icon: Facebook, label: "Facebook", href: "https://www.facebook.com" },
                { icon: Youtube, label: "YouTube", href: "https://www.youtube.com" },
                { icon: Mail, label: "Écrire à la Fondation", href: "mailto:contact@griote.org" },
              ].map(({ icon: Icon, label, href }) => (
                <a
                  key={label}
                  href={href}
                  aria-label={label}
                  target="_blank"
                  rel="noreferrer"
                  className="grid size-10 place-items-center rounded-full border border-white/15 transition-colors hover:border-accent hover:text-accent"
                >
                  <Icon className="size-[1.15rem]" />
                </a>
              ))}
            </div>
          </div>

          <div className="grid grid-cols-2 gap-8 sm:grid-cols-3">
            {columns.map((column) => (
              <div key={column.title}>
                <h3 className="font-sans text-xs font-semibold uppercase tracking-[0.2em] text-accent">{column.title}</h3>
                <ul className="mt-4 space-y-3">
                  {column.links.map((link) => (
                    <li key={link.to}>
                      <Link to={link.to} className="text-[0.95rem] text-white/70 transition-colors hover:text-white">
                        {link.label}
                      </Link>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </div>

        <div className="mt-14 flex flex-col gap-2 border-t border-white/10 pt-6 text-sm text-white/50 sm:flex-row sm:justify-between">
          <p>© {new Date().getFullYear()} Fondation Griote</p>
          <p>Fait en Afrique, pour le savoir africain.</p>
        </div>
      </div>
    </footer>
  )
}
