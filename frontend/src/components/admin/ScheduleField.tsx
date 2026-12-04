import { useId, useState } from "react"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { deviceTimeZone, formatSchedule, scheduleError, schedulePresets, toInputValue } from "@/lib/schedule"
import { cn } from "@/lib/utils"

interface ScheduleFieldProps {
  /** A datetime-local value. */
  value: string
  onChange: (value: string) => void
}

/** The date and time something goes online, with the usual choices one tap away. */
export function ScheduleField({ value, onChange }: ScheduleFieldProps) {
  const id = useId()
  const [now] = useState(() => new Date())
  const error = value ? scheduleError(value) : null

  return (
    <div className="space-y-2.5">
      <div className="flex flex-wrap gap-1.5">
        {schedulePresets(now).map((preset) => (
          <button
            key={preset.label}
            type="button"
            aria-pressed={value === preset.value}
            onClick={() => onChange(preset.value)}
            className={cn(
              "h-8 rounded-full border px-3 text-xs font-medium transition-[background-color,color,border-color,transform] duration-150 active:scale-95",
              value === preset.value ? "border-transparent bg-ink text-white" : "border-border bg-background hover:bg-secondary",
            )}
          >
            {preset.label}
          </button>
        ))}
      </div>
      <div className="space-y-1">
        <Label htmlFor={id} className="text-xs text-muted-foreground">Date et heure</Label>
        <Input id={id} type="datetime-local" min={toInputValue(now)} value={value} onChange={(event) => onChange(event.target.value)} />
      </div>
      <p aria-live="polite" className={cn("text-xs", error ? "text-destructive" : "text-muted-foreground")}>
        {error ?? (value ? `En ligne ${formatSchedule(value)}, heure de votre appareil (${deviceTimeZone()}).` : `Heure de votre appareil (${deviceTimeZone()}).`)}
      </p>
    </div>
  )
}
