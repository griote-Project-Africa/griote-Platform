import type { SiteField } from "@/lib/site/fields"

/** Why the value cannot be saved as it stands, in the words shown to the admin. */
export function problemOf(field: SiteField, value: string): string | undefined {
  if (!value.trim()) return field.optional ? undefined : "Ce champ ne peut pas rester vide : rétablissez plutôt l'original."
  if (field.kind === "link" && !/^https?:\/\/\S+$/.test(value.trim())) return "Le lien doit commencer par https:// et ne contenir aucun espace."
  if (field.kind === "email" && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim())) return "Cette adresse e-mail n'est pas valide."
  return undefined
}
