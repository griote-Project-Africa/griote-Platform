import { AFRICAN_COUNTRY_CODES, COUNTRIES } from "@/lib/countries"

const names = new Intl.DisplayNames(["fr"], { type: "region" })

/** The flag emoji of an ISO country code, built from its two letters. */
function flagOf(code: string) {
  return [...code.toUpperCase()].map((letter) => String.fromCodePoint(127397 + letter.charCodeAt(0))).join("")
}

/** A country as an administrator reads it: its flag and its French name, whatever the list knows. */
export function countryLabel(code: string) {
  const upper = code.toUpperCase()
  const known = COUNTRIES.find((country) => country.code === upper)
  if (known) return { flag: known.flag, name: known.name }
  let name = upper
  try {
    name = names.of(upper) ?? upper
  } catch {
    // An unknown code stays as it is: better a code than nothing.
  }
  return { flag: /^[A-Z]{2}$/.test(upper) ? flagOf(upper) : "", name }
}

export const isAfrican = (code: string) => AFRICAN_COUNTRY_CODES.has(code.toUpperCase())
