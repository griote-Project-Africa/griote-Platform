import { useEffect, useState } from "react"
import { useNavigate } from "react-router-dom"

import { useAuth } from "@/auth/useAuth"
import { Bank, Journal, Megaphone, Notes, Plus, Search, User } from "@/components/icons"
import {
  CommandDialog,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/components/ui/command"

interface CommandMenuProps {
  open: boolean
  onOpenChange: (open: boolean) => void
}

/** Search and shortcuts in one place; opens with the search button or with Ctrl/⌘ K. */
export function CommandMenu({ open, onOpenChange }: CommandMenuProps) {
  const navigate = useNavigate()
  const { isAuthenticated, user } = useAuth()
  const [query, setQuery] = useState("")

  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
        event.preventDefault()
        onOpenChange(!open)
      }
    }
    window.addEventListener("keydown", onKey)
    return () => window.removeEventListener("keydown", onKey)
  }, [open, onOpenChange])

  const go = (to: string) => {
    onOpenChange(false)
    setQuery("")
    navigate(to)
  }

  return (
    <CommandDialog open={open} onOpenChange={onOpenChange}>
      <CommandInput placeholder="Chercher un mémoire, un article, un auteur…" value={query} onValueChange={setQuery} />
      <CommandList>
        <CommandEmpty>Aucun raccourci. Appuyez sur Entrée pour chercher dans les mémoires.</CommandEmpty>
        {query.trim() && (
          <CommandGroup heading="Recherche">
            <CommandItem value={`chercher ${query}`} onSelect={() => go(`/depots?q=${encodeURIComponent(query.trim())}`)}>
              <Search /> Chercher « {query.trim()} » dans les mémoires
            </CommandItem>
            <CommandItem value={`blog ${query}`} onSelect={() => go(`/articles?q=${encodeURIComponent(query.trim())}`)}>
              <Notes /> Chercher « {query.trim()} » dans le blog
            </CommandItem>
          </CommandGroup>
        )}
        <CommandGroup heading="Aller à">
          <CommandItem onSelect={() => go("/depots")}><Journal /> Mémoires</CommandItem>
          <CommandItem onSelect={() => go("/articles")}><Notes /> Blog</CommandItem>
          <CommandItem onSelect={() => go("/annonces")}><Megaphone /> Annonces</CommandItem>
          <CommandItem onSelect={() => go("/a-propos")}><Bank /> La Fondation</CommandItem>
        </CommandGroup>
        <CommandGroup heading="Mon espace">
          {isAuthenticated ? (
            user?.role === "ADMIN" ? (
              <CommandItem onSelect={() => go("/admin")}><Bank /> Espace d'administration</CommandItem>
            ) : (
              <>
                <CommandItem onSelect={() => go("/mon-compte/depot-creation")}><Plus /> Déposer un mémoire</CommandItem>
                <CommandItem onSelect={() => go("/mon-compte")}><User /> Mon espace</CommandItem>
              </>
            )
          ) : (
            <>
              <CommandItem onSelect={() => go("/connexion")}><User /> Se connecter</CommandItem>
              <CommandItem onSelect={() => go("/inscription")}><Plus /> Créer un compte</CommandItem>
            </>
          )}
        </CommandGroup>
      </CommandList>
    </CommandDialog>
  )
}
