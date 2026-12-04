import type { PublicationMode } from '@/components/admin/PublicationPicker';

export interface AnnouncementFormData {
  title: string;
  content: string;
  cover?: File;
  is_featured?: boolean;
  /** What to do once the text is saved; `at` is the instant chosen when scheduling. */
  publication: { mode: PublicationMode; at?: string };
}
