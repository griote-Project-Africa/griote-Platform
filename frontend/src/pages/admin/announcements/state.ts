import type { Announcement, AnnouncementStatus } from '../../../types/announcement';

export type AnnouncementState = AnnouncementStatus | 'SCHEDULED';

/** A planned announcement stays a draft on the server; in the back office it counts as scheduled. */
export const stateOf = (announcement: Announcement): AnnouncementState =>
  announcement.scheduled_at ? 'SCHEDULED' : announcement.status;
