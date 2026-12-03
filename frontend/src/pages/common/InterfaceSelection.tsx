import { Navigate, useNavigate } from "react-router-dom"

import { useAuth } from "@/auth/useAuth"
import { Logo } from "@/components/brand/Logo"
import { ArrowRight, Dashboard, User } from "@/components/icons"
import { Stagger, StaggerItem } from "@/components/motion/primitives"
import { usePageMeta } from "@/hooks/usePageMeta"

const choices = [
  { to: "/admin", icon: Dashboard, title: "Espace administration", text: "Relire les mémoires, publier, suivre l'activité." },
  { to: "/mon-compte", icon: User, title: "Mon espace membre", text: "Mes mémoires, mon profil et ma sécurité." },
]

export default function InterfaceSelection() {
  usePageMeta("Choisir un espace — Griote Foundation")
  const { user } = useAuth()
  const navigate = useNavigate()

  if (!user || user.role !== "ADMIN") return <Navigate to="/" replace />

  return (
    <main className="relative grid min-h-dvh place-items-center overflow-hidden bg-ink px-5 py-10 text-white">
      <div className="relative flex w-full max-w-2xl flex-col items-center gap-10">
        <Logo inverse />
        <div className="text-center">
          <h1 className="text-4xl text-white">Bonjour {user.first_name}</h1>
          <p className="mt-2 text-white/70">Où souhaitez-vous aller ?</p>
        </div>
        <Stagger className="grid w-full gap-4 sm:grid-cols-2">
          {choices.map(({ to, icon: Icon, title, text }) => (
            <StaggerItem key={to}>
              <button
                onClick={() => navigate(to)}
                className="group flex h-full w-full flex-col items-start gap-4 rounded-2xl border border-white/15 bg-white/5 p-6 text-left transition-[background-color,border-color,transform] duration-300 ease-out-expo hover:-translate-y-1 hover:border-white/40 hover:bg-white/10 active:scale-[0.98]"
              >
                <span className="grid size-12 place-items-center rounded-xl bg-accent text-white">
                  <Icon className="size-6" />
                </span>
                <span className="text-display text-2xl">{title}</span>
                <span className="text-sm text-white/70">{text}</span>
                <ArrowRight className="mt-auto size-5 text-white transition-transform duration-300 ease-out-expo group-hover:translate-x-1" />
              </button>
            </StaggerItem>
          ))}
        </Stagger>
      </div>
    </main>
  )
}
