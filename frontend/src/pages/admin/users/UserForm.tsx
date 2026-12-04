import { useState } from "react"
import type { ChangeEvent, FormEvent } from "react"
import { Input } from "../../../components/ui/input"
import { Button } from "../../../components/ui/button"
import { Label } from "../../../components/ui/label"
import { DialogFooter } from "../../../components/ui/dialog"
import { Loader2 } from "@/components/icons"
import { PASSWORD_HINT, passwordProblem } from "@/lib/password"
import type { UserFormData } from "./types"

interface Props {
  loading?: boolean
  onSubmit: (data: UserFormData) => void
}

export default function UserForm({ loading, onSubmit }: Props) {
  const [formData, setFormData] = useState<UserFormData>({
    email: '',
    password: '',
    first_name: '',
    last_name: '',
  })

  const [weak, setWeak] = useState<string>()

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    const problem = passwordProblem(formData.password)
    setWeak(problem)
    if (!problem) onSubmit(formData)
  }

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    setFormData((prev) => ({ ...prev, [e.target.id]: e.target.value }))
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <Label htmlFor="first_name">Prénom</Label>
          <Input
            id="first_name"
            value={formData.first_name}
            onChange={handleChange}
            required
          />
        </div>
        <div>
          <Label htmlFor="last_name">Nom</Label>
          <Input
            id="last_name"
            value={formData.last_name}
            onChange={handleChange}
            required
          />
        </div>
      </div>
      <div>
        <Label htmlFor="email">Email</Label>
        <Input
          id="email"
          type="email"
          value={formData.email}
          onChange={handleChange}
          required
        />
      </div>
      <div>
        <Label htmlFor="password">Mot de passe</Label>
        <Input
          id="password"
          type="password"
          value={formData.password}
          onChange={handleChange}
          autoComplete="new-password"
          aria-invalid={!!weak}
          required
        />
        <p className={`mt-1.5 text-xs ${weak ? "text-destructive" : "text-muted-foreground"}`}>{weak ?? PASSWORD_HINT}</p>
      </div>
      <DialogFooter>
        <Button type="submit" disabled={loading}>
          {loading && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Créer
        </Button>
      </DialogFooter>
    </form>
  )
}
