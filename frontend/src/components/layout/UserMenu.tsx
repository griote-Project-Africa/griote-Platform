import { useNavigate } from "react-router-dom"

import { useAuth } from "@/auth/useAuth"
import { Bank, Journal, LogOut, Plus, User } from "@/components/icons"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { assetUrl, initials } from "@/lib/assets"

export function UserMenu() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  if (!user) return null

  return (
    <DropdownMenu>
      <DropdownMenuTrigger className="rounded-full outline-offset-4 transition-transform active:scale-95" aria-label="Mon compte">
        <Avatar className="size-9 border border-border">
          <AvatarImage src={assetUrl(user.profile_picture)} alt="" />
          <AvatarFallback className="bg-primary text-xs font-semibold text-primary-foreground">
            {initials(user.first_name, user.last_name)}
          </AvatarFallback>
        </Avatar>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end" className="w-60">
        <DropdownMenuLabel className="font-normal">
          <p className="text-sm font-semibold">{user.first_name} {user.last_name}</p>
          <p className="truncate text-xs text-muted-foreground">{user.email}</p>
        </DropdownMenuLabel>
        <DropdownMenuSeparator />
        {user.role === "ADMIN" ? (
          <DropdownMenuItem onSelect={() => navigate("/admin")}><Bank /> Administration</DropdownMenuItem>
        ) : (
          <>
            <DropdownMenuItem onSelect={() => navigate("/mon-compte")}><User /> Mon espace</DropdownMenuItem>
            <DropdownMenuItem onSelect={() => navigate("/mon-compte/depot-creation")}><Plus /> Déposer un mémoire</DropdownMenuItem>
            <DropdownMenuItem onSelect={() => navigate("/mon-compte?onglet=memoires")}><Journal /> Mes mémoires</DropdownMenuItem>
          </>
        )}
        <DropdownMenuSeparator />
        <DropdownMenuItem
          onSelect={async () => {
            await logout()
            navigate("/")
          }}
        >
          <LogOut /> Se déconnecter
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  )
}
