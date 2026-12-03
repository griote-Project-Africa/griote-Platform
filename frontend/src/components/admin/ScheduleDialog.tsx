import { useState } from "react"
import { ScheduleField } from "@/components/admin/ScheduleField"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { scheduleError, schedulePresets, toInputValue, toInstant } from "@/lib/schedule"

interface ScheduleDialogProps {
  title: string
  /** The date already planned, if any. */
  current?: string | null
  pending?: boolean
  onClose: () => void
  onSchedule: (instant: string) => void
  onUnschedule: () => void
}

/** Plans, moves or cancels the publication of one piece from a list. Mount it only while it is open. */
export function ScheduleDialog({ title, current, pending, onClose, onSchedule, onUnschedule }: ScheduleDialogProps) {
  const [date, setDate] = useState(() => (current ? toInputValue(new Date(current)) : schedulePresets()[0].value))

  return (
    <Dialog open onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="max-w-md">
        <DialogHeader>
          <DialogTitle>{current ? "Modifier la programmation" : "Programmer la publication"}</DialogTitle>
          <DialogDescription className="line-clamp-2">{title}</DialogDescription>
        </DialogHeader>
        <ScheduleField value={date} onChange={setDate} />
        <DialogFooter className="gap-2 sm:items-center">
          {current && (
            <Button type="button" variant="ghost" className="text-destructive sm:mr-auto" disabled={pending} onClick={onUnschedule}>
              Annuler la programmation
            </Button>
          )}
          <Button type="button" variant="ghost" onClick={onClose}>Fermer</Button>
          <Button type="button" disabled={pending || scheduleError(date) !== null} onClick={() => onSchedule(toInstant(date))}>
            Programmer
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
