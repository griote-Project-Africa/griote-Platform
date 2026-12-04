// Mirrors the PasswordPolicy of the API: it rejects what this lets through otherwise.
export const PASSWORD_HINT = "8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial."

export function passwordRules(value: string): boolean[] {
  return [
    value.length >= 8,
    /\p{Ll}/u.test(value) && /\p{Lu}/u.test(value),
    /\p{Nd}/u.test(value),
    /[^\p{Ll}\p{Lu}\p{Nd}\s]/u.test(value),
  ]
}

export function passwordProblem(value: string): string | undefined {
  return passwordRules(value).every(Boolean) ? undefined : `Il faut ${PASSWORD_HINT}`
}
