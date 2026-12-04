import BrandonImg from "@/assets/staff/Brandon.jpeg"
import DanielImg from "@/assets/staff/Daniel.jpeg"
import IdrissImg from "@/assets/staff/Idriss.jpeg"
import { PageHeader } from "@/components/content/PageHeader"
import { Linkedin, Mail } from "@/components/icons"
import { Stagger, StaggerItem } from "@/components/motion/primitives"
import { usePageMeta } from "@/hooks/usePageMeta"

const executives = [
  { name: "Daniel Ekwel", role: "Président national", image: DanielImg, email: "danielekwel4@gmail.com", linkedin: "https://www.linkedin.com/in/daniel-ekwel" },
  { name: "Idriss Nango", role: "Vice-président", image: IdrissImg, linkedin: "https://www.linkedin.com/in/idriss-nango-706abb253" },
  { name: "Brandon Kamga", role: "Vice-président", image: BrandonImg, email: "brandonkamga237@gmail.com", linkedin: "https://www.linkedin.com/in/brandon-duclerc-tamwa-kamga/" },
]

export default function ExecutiveBoard() {
  usePageMeta("Bureau exécutif — Griote Project", "L'équipe dirigeante de Griote Project.")
  return (
    <>
      <PageHeader title="Le bureau exécutif" description="Celles et ceux qui pilotent le projet et garantissent la qualité de chaque publication." photo="dakar" />
      <div className="mx-auto max-w-7xl px-5 py-8 sm:px-8 sm:pb-20">
        <Stagger className="grid gap-8 sm:grid-cols-2 lg:grid-cols-3">
          {executives.map((person) => (
            <StaggerItem key={person.name} className="group">
              <div className="aspect-[4/5] overflow-hidden rounded-2xl bg-secondary">
                <img src={person.image} alt={person.name} className="size-full object-cover object-top transition-transform duration-700 ease-out-expo group-hover:scale-[1.04]" loading="lazy" />
              </div>
              <h2 className="mt-5 text-2xl">{person.name}</h2>
              <p className="text-gold-deep">{person.role}</p>
              <div className="mt-3 flex gap-2">
                {person.email && (
                  <a href={`mailto:${person.email}`} aria-label={`Écrire à ${person.name}`} className="grid size-10 place-items-center rounded-full border border-input transition-colors hover:border-primary hover:text-primary">
                    <Mail className="size-[1.1rem]" />
                  </a>
                )}
                <a href={person.linkedin} target="_blank" rel="noreferrer" aria-label={`LinkedIn de ${person.name}`} className="grid size-10 place-items-center rounded-full border border-input transition-colors hover:border-primary hover:text-primary">
                  <Linkedin className="size-[1.1rem]" />
                </a>
              </div>
            </StaggerItem>
          ))}
        </Stagger>
      </div>
    </>
  )
}
