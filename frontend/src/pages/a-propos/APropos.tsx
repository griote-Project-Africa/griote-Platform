import { Link } from "react-router-dom"

import { ArrowRight } from "@/components/icons"
import { photoCredits } from "@/lib/photoCredits"
import { Photo } from "@/components/media/Photo"
import { Reveal, SplitWords, Stagger, StaggerItem } from "@/components/motion/primitives"
import { Button } from "@/components/ui/button"
import { usePageMeta } from "@/hooks/usePageMeta"

const pillars = [
  {
    title: "Préserver",
    text: "Trop de mémoires et de thèses soutenus sur le continent restent sur une étagère de faculté, sans jamais être lus au-delà du jury. La Fondation Griote leur donne une archive durable : chaque travail est relu à la main, vérifié sur justificatifs, puis publié avec un résumé ouvert à tous et un texte intégral réservé aux membres.",
  },
  {
    title: "Innover",
    text: "Le griot transmettait la mémoire par la parole ; nous la transmettons aussi par les outils. À partir des travaux déposés, nous construisons Griote AI et des services ouverts, pensés pour nos langues, nos disciplines et nos réalités, afin que la recherche africaine nourrisse les technologies qui en parlent.",
  },
  {
    title: "Valoriser",
    text: "Valoriser une recherche, c'est lui donner un public, un auteur reconnu et des interlocuteurs. Dès que son premier travail est accepté, un membre devient auteur vérifié : il a sa page publique et peut être contacté par la plateforme. La Fondation tisse aussi des liens entre universités du continent et du monde, pour encourager l'excellence.",
  },
]

export default function APropos() {
  usePageMeta("La Fondation — Griote Foundation", "La Fondation Griote préserve et diffuse le savoir académique africain.")
  return (
    <>
      <section className="relative isolate flex min-h-[26rem] items-end overflow-hidden bg-ink text-white lg:min-h-[30rem]">
        <Photo slot="campus" dark className="absolute inset-0 -z-10 opacity-70" />
        <div className="absolute inset-0 -z-10 bg-gradient-to-t from-ink/90 via-ink/40 to-ink/30" />
        <div className="pointer-events-none absolute inset-x-0 top-0 -z-10 h-32 bg-gradient-to-b from-ink/75 to-transparent" />
        <div className="mx-auto w-full max-w-7xl px-5 pt-28 pb-16 sm:px-8 sm:pb-24 lg:pb-28">
          <SplitWords text="Le savoir africain mérite sa propre mémoire." emphasis={["mémoire."]} className="max-w-4xl text-[2.4rem] leading-[0.98] text-white sm:text-[4.2rem]" />
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-5 py-12 sm:px-8 sm:py-16">
        <Stagger className="grid gap-10 md:grid-cols-3 md:gap-0">
          {pillars.map(({ title, text }) => (
            <StaggerItem key={title} className="flex flex-col gap-4 border-l-[3px] border-[#edc546] pl-6 md:pr-8">
              <h2 className="text-3xl">{title}</h2>
              <p className="text-[1.02rem] leading-[1.75] text-muted-foreground">{text}</p>
            </StaggerItem>
          ))}
        </Stagger>
      </section>

      <section className="bg-secondary">
      <div className="mx-auto grid max-w-7xl grid-cols-1 items-center gap-10 px-5 py-12 sm:px-8 sm:py-16 lg:grid-cols-2 lg:gap-20">
        <Reveal><Photo slot="discussion" className="aspect-[5/4] rounded-[2rem]" /></Reveal>
        <Reveal delay={0.1} className="flex flex-col items-start gap-6">
          <h2 className="text-[2.2rem] sm:text-5xl">Une équipe qui relit chaque travail.</h2>
          <Button asChild size="lg" className="rounded-full">
            <Link to="/a-propos/bureau-executif">Le bureau exécutif <ArrowRight /></Link>
          </Button>
        </Reveal>
      </div>
      </section>

      <section className="px-3 py-3 sm:px-5 sm:py-5">
        <Reveal className="relative mx-auto max-w-[96rem] overflow-hidden rounded-[2rem] bg-ink text-white sm:rounded-[2.5rem]">
          <Photo slot="graduation" dark className="absolute inset-0 opacity-55" />
          <div className="absolute inset-0 bg-gradient-to-r from-ink/90 via-ink/50 to-transparent" />
          <div className="relative flex min-h-[22rem] max-w-2xl flex-col items-start justify-end gap-6 p-8 sm:p-14">
            <h2 className="text-[2.2rem] text-white sm:text-5xl">Vous avez soutenu un mémoire ou une thèse ?</h2>
            <Button asChild size="lg" variant="accent" className="rounded-full">
              <Link to="/inscription">Rejoindre la Fondation <ArrowRight /></Link>
            </Button>
          </div>
        </Reveal>
      </section>

      <section className="mx-auto max-w-7xl px-5 pb-16 sm:px-8">
        <details className="group border-t border-border pt-6 text-sm text-muted-foreground">
          <summary className="cursor-pointer font-medium text-foreground">Crédits photographiques</summary>
          <ul className="mt-4 grid grid-cols-1 gap-x-8 gap-y-2 sm:grid-cols-2">
            {photoCredits.map((credit) => (
              <li key={credit.url}>
                <a href={credit.url} target="_blank" rel="noreferrer" className="underline-offset-4 hover:underline">{credit.title}</a>, {credit.author}, {credit.license}, via Wikimedia Commons
              </li>
            ))}
          </ul>
        </details>
      </section>
    </>
  )
}
