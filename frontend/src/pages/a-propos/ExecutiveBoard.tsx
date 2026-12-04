import { PageHeader } from "@/components/content/PageHeader"
import { Linkedin, Mail } from "@/components/icons"
import { Photo } from "@/components/media/Photo"
import { Stagger, StaggerItem } from "@/components/motion/primitives"
import { editable } from "@/lib/site/editable"
import { usePageMeta } from "@/hooks/usePageMeta"
import { initials } from "@/lib/assets"
import { imageAddress, useSite } from "@/lib/site/content"
import { BOARD_SEATS } from "@/lib/site/fields"

export default function ExecutiveBoard() {
  usePageMeta("Bureau exécutif — Griote Project", "L'équipe dirigeante de Griote Project.")
  const t = useSite()
  const members = Array.from({ length: BOARD_SEATS }, (_, index) => {
    const seat = `board.member.${index + 1}`
    return {
      seat,
      name: t(`${seat}.name`),
      role: t(`${seat}.role`),
      photo: imageAddress(t(`${seat}.photo`)),
      linkedin: t(`${seat}.linkedin.url`),
      email: t(`${seat}.contact.email`),
    }
  }).filter((person) => person.name)

  return (
    <>
      <PageHeader site="board" />
      <div className="mx-auto max-w-7xl px-5 py-8 sm:px-8 sm:pb-20">
        <Stagger className="grid gap-8 sm:grid-cols-2 lg:grid-cols-3">
          {members.map((person) => (
            <StaggerItem key={person.seat} className="group">
              <div {...editable(`${person.seat}.photo`)} className="aspect-[4/5] overflow-hidden rounded-2xl bg-secondary">
                {person.photo ? (
                  <Photo src={person.photo} alt={person.name} className="size-full" imgClassName="object-top transition-transform duration-700 ease-out-expo group-hover:scale-[1.04]" />
                ) : (
                  <span aria-hidden className="grid size-full place-items-center text-6xl font-semibold text-muted-foreground">{initials(...person.name.split(/\s+/))}</span>
                )}
              </div>
              <h2 {...editable(`${person.seat}.name`)} className="mt-5 text-2xl">{person.name}</h2>
              <p {...editable(`${person.seat}.role`)} className="text-gold-deep">{person.role}</p>
              <div className="mt-3 flex gap-2">
                {person.email && (
                  <a {...editable(`${person.seat}.contact.email`)} href={`mailto:${person.email}`} aria-label={`Écrire à ${person.name}`} className="grid size-10 place-items-center rounded-full border border-input transition-colors hover:border-primary hover:text-primary">
                    <Mail className="size-[1.1rem]" />
                  </a>
                )}
                {/^https?:\/\//.test(person.linkedin) && (
                  <a {...editable(`${person.seat}.linkedin.url`)} href={person.linkedin} target="_blank" rel="noreferrer" aria-label={`LinkedIn de ${person.name}`} className="grid size-10 place-items-center rounded-full border border-input transition-colors hover:border-primary hover:text-primary">
                    <Linkedin className="size-[1.1rem]" />
                  </a>
                )}
              </div>
            </StaggerItem>
          ))}
        </Stagger>
      </div>
    </>
  )
}
