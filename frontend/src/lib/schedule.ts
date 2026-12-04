const pad = (value: number) => String(value).padStart(2, "0")

/** The value a datetime-local input expects, in the time of the device. */
export const toInputValue = (at: Date) =>
  `${at.getFullYear()}-${pad(at.getMonth() + 1)}-${pad(at.getDate())}T${pad(at.getHours())}:${pad(at.getMinutes())}`

export const toInstant = (inputValue: string) => new Date(inputValue).toISOString()

export function scheduleError(inputValue: string): string | null {
  if (!inputValue) return "Choisissez la date et l'heure de publication."
  if (new Date(inputValue).getTime() <= Date.now()) return "La date de publication doit être dans le futur."
  return null
}

function morning(daysAhead: number, from: Date): Date {
  const at = new Date(from)
  at.setDate(at.getDate() + daysAhead)
  at.setHours(8, 0, 0, 0)
  return at
}

export function schedulePresets(now = new Date()): { label: string; value: string }[] {
  const untilMonday = (8 - now.getDay()) % 7 || 7
  return [
    { label: "Demain, 8 h", value: toInputValue(morning(1, now)) },
    { label: "Lundi, 8 h", value: toInputValue(morning(untilMonday, now)) },
    { label: "Dans une semaine", value: toInputValue(morning(7, now)) },
  ]
}

const moment = new Intl.DateTimeFormat("fr-FR", { weekday: "short", day: "numeric", month: "short", hour: "2-digit", minute: "2-digit" })

export const formatSchedule = (value: string) => moment.format(new Date(value))

export const deviceTimeZone = () => Intl.DateTimeFormat().resolvedOptions().timeZone
